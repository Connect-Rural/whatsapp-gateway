package com.crdev.whatsapp_gateway.business.webhook;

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
import java.time.LocalDateTime;
import java.time.ZoneOffset;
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

        log.info("[WhatsApp] Mensaje recibido - tenant: {}, de: {}, tipo: {}", tenant.getTenantKey(), message.getFrom(), message.getType());

        senderService.markAsRead(tenant, message.getId());

        MessageType type = resolveMessageType(message.getType());
        String content = extractContent(message);

        messageLogService.save(tenant.getTenantKey(), MessageDirection.INBOUND,
                message.getFrom(), tenant.getPhoneNumberId(), type, content,
                message.getId(), MessageStatus.RECEIVED);

        GatewayMessageDto gatewayMessage = GatewayMessageDto.builder()
                .id(message.getId())
                .from(message.getFrom())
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
