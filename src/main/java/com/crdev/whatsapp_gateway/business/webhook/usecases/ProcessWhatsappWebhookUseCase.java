package com.crdev.whatsapp_gateway.business.webhook.usecases;

import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappChangeDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappEntryDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappMessageDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappMetadataDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappStatusDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappValueDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappWebhookPayloadDto;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.business.webhook.WhatsappWebhookService;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessWhatsappWebhookUseCase {

    private final TenantService tenantService;
    private final WhatsappWebhookService webhookService;

    private final Set<String> processedMessageIds = Collections.newSetFromMap(
            new LinkedHashMap<>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > 1000;
                }
            }
    );

    public void execute(WhatsappWebhookPayloadDto payload) {
        if (!"whatsapp_business_account".equals(payload.getObject())) {
            log.warn("[Webhook] Payload ignorado - objeto desconocido: {}", payload.getObject());
            return;
        }

        if (CollectionUtils.isEmpty(payload.getEntry())) return;

        for (WhatsappEntryDto entry : payload.getEntry()) {
            if (CollectionUtils.isEmpty(entry.getChanges())) continue;

            for (WhatsappChangeDto change : entry.getChanges()) {
                if (!"messages".equals(change.getField())) continue;

                WhatsappValueDto value = change.getValue();
                if (value == null) continue;

                // Resolver tenant por phone_number_id del payload
                TenantEntity tenant = resolveTenant(value.getMetadata());
                if (tenant == null) continue;

                if (!CollectionUtils.isEmpty(value.getMessages())) {
                    for (WhatsappMessageDto message : value.getMessages()) {
                        if (message.getId() != null && !processedMessageIds.add(message.getId())) {
                            log.warn("[Webhook] Mensaje duplicado ignorado - id: {}", message.getId());
                            continue;
                        }
                        webhookService.processMessage(tenant, message);
                    }
                }

                if (!CollectionUtils.isEmpty(value.getStatuses())) {
                    for (WhatsappStatusDto status : value.getStatuses()) {
                        webhookService.processStatus(tenant, status);
                    }
                }
            }
        }
    }

    private TenantEntity resolveTenant(WhatsappMetadataDto metadata) {
        if (metadata == null || metadata.getPhoneNumberId() == null) {
            log.warn("[Webhook] Evento ignorado - metadata o phone_number_id ausente");
            return null;
        }
        TenantEntity tenant = tenantService.findByPhoneNumberId(metadata.getPhoneNumberId()).orElse(null);
        if (tenant == null) {
            log.warn("[Webhook] Evento ignorado - no hay tenant para phone_number_id: {}", metadata.getPhoneNumberId());
        }
        return tenant;
    }
}
