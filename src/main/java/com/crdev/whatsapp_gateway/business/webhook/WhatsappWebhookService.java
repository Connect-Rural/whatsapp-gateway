package com.crdev.whatsapp_gateway.business.webhook;

import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappMessageDto;
import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappStatusDto;
import com.crdev.whatsapp_gateway.business.message.MessageLogService;
import com.crdev.whatsapp_gateway.business.queue.WhatsappEventPublisher;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayMessageDto;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayStatusDto;
import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageStatus;
import com.crdev.whatsapp_gateway.data.message.MessageType;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsappWebhookService {

    private final WhatsappMessageSenderService senderService;
    private final WhatsappEventPublisher eventPublisher;
    private final MessageLogService messageLogService;

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

    public void processMessage(TenantEntity tenant, WhatsappMessageDto message) {
        if (messageLogService.existsByWaMessageId(message.getId())) {
            log.warn("[WhatsApp] Mensaje duplicado ignorado - id: {}, tenant: {}", message.getId(), tenant.getTenantKey());
            return;
        }

        String from = normalizePhoneNumber(message.getFrom());
        log.info("[WhatsApp] Mensaje recibido - tenant: {}, de: {}, tipo: {}", tenant.getTenantKey(), from, message.getType());

        senderService.markAsRead(tenant, message.getId());

        MessageType type = resolveMessageType(message.getType());
        String content = extractContent(message);

        messageLogService.save(tenant.getTenantKey(), MessageDirection.INBOUND,
                from, tenant.getPhoneNumberId(), type, content,
                message.getId(), MessageStatus.RECEIVED);

        GatewayMessageDto gatewayMessage = GatewayMessageDto.builder()
                .id(message.getId())
                .from(from)
                .type(message.getType())
                .text(message.getText() != null ? message.getText().getBody() : null)
                .receivedAt(nowIso())
                .build();

        eventPublisher.publish(GatewayEventDto.builder()
                .tenantKey(tenant.getTenantKey().toString())
                .callbackUrl(tenant.getCallbackUrl())
                .event("MESSAGE_RECEIVED")
                .timestamp(nowIso())
                .message(gatewayMessage)
                .build());

        sendWelcomeMessage(tenant, from);
    }

    public void processStatus(TenantEntity tenant, WhatsappStatusDto status) {
        log.info("[WhatsApp] Estado recibido - tenant: {}, id: {}, estado: {}", tenant.getTenantKey(), status.getId(), status.getStatus());

        GatewayStatusDto gatewayStatus = GatewayStatusDto.builder()
                .messageId(status.getId())
                .status(status.getStatus().toUpperCase())
                .recipient(status.getRecipientId())
                .updatedAt(nowIso())
                .build();

        eventPublisher.publish(GatewayEventDto.builder()
                .tenantKey(tenant.getTenantKey().toString())
                .callbackUrl(tenant.getCallbackUrl())
                .event("MESSAGE_STATUS_UPDATED")
                .timestamp(nowIso())
                .status(gatewayStatus)
                .build());
    }

    private MessageType resolveMessageType(String type) {
        if (type == null) return MessageType.TEXT;
        try {
            return MessageType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return MessageType.TEXT;
        }
    }

    private void sendWelcomeMessage(TenantEntity tenant, String to) {
        try {
            SendMessageRequest request = new SendMessageRequest();
            request.setTo(to);
            request.setType(MessageType.TEXT);
            request.setText("Bienvenido a " + tenant.getName());

            String waMessageId = senderService.send(tenant, request);

            messageLogService.save(tenant.getTenantKey(), MessageDirection.OUTBOUND,
                    tenant.getPhoneNumberId(), to, MessageType.TEXT,
                    request.getText(), waMessageId, MessageStatus.SENT);

            log.info("[WhatsApp] Bienvenida enviada a {} - tenant: {}", to, tenant.getTenantKey());
        } catch (Exception e) {
            log.warn("[WhatsApp] No se pudo enviar bienvenida a {} - tenant: {}: {}", to, tenant.getTenantKey(), e.getMessage());
        }
    }

    // México: WhatsApp envía el 'from' con formato legacy 521XXXXXXXXXX (13 dígitos).
    // La API de envío requiere 52XXXXXXXXXX (12 dígitos). Se elimina el '1' intermedio.
    private String normalizePhoneNumber(String phone) {
        if (phone != null && phone.startsWith("521") && phone.length() == 13) {
            return "52" + phone.substring(3);
        }
        return phone;
    }

    private String extractContent(WhatsappMessageDto message) {
        if (message.getText() != null) return message.getText().getBody();
        if (message.getImage() != null) return "media_id:" + message.getImage().getId();
        if (message.getVideo() != null) return "media_id:" + message.getVideo().getId();
        if (message.getAudio() != null) return "media_id:" + message.getAudio().getId();
        if (message.getDocument() != null) return "media_id:" + message.getDocument().getId();
        if (message.getReaction() != null) return message.getReaction().getEmoji() + ":" + message.getReaction().getMessageId();
        return null;
    }

    private String nowIso() {
        return ISO.format(Instant.now());
    }
}
