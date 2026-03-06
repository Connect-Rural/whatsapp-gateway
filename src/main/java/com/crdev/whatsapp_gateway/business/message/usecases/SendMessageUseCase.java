package com.crdev.whatsapp_gateway.business.message.usecases;

import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.business.message.MessageLogService;
import com.crdev.whatsapp_gateway.business.webhook.WhatsappMessageSenderService;
import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageStatus;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendMessageUseCase {

    private final WhatsappMessageSenderService senderService;
    private final MessageLogService messageLogService;

    public void execute(TenantEntity tenant, SendMessageRequest request) {
        if (!tenant.getAllowedMessageTypes().contains(request.getType())) {
            throw new IllegalArgumentException(
                    "Tipo de mensaje '" + request.getType() + "' no permitido para este tenant"
            );
        }

        String waMessageId;
        MessageStatus status;

        try {
            waMessageId = senderService.send(tenant, request);
            status = MessageStatus.SENT;
        } catch (Exception e) {
            messageLogService.save(tenant.getTenantKey(), MessageDirection.OUTBOUND,
                    tenant.getPhoneNumberId(), request.getTo(),
                    request.getType(), extractContent(request),
                    null, MessageStatus.FAILED);
            throw e;
        }

        messageLogService.save(tenant.getTenantKey(), MessageDirection.OUTBOUND,
                tenant.getPhoneNumberId(), request.getTo(),
                request.getType(), extractContent(request),
                waMessageId, status);
    }

    private String extractContent(SendMessageRequest request) {
        if (request.getText() != null) return request.getText();
        if (request.getTemplateName() != null) return "template:" + request.getTemplateName();
        if (request.getMediaUrl() != null) return request.getMediaUrl();
        return null;
    }
}
