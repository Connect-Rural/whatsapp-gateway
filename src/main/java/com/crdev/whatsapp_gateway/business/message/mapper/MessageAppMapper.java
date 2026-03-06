package com.crdev.whatsapp_gateway.business.message.mapper;

import com.crdev.whatsapp_gateway.app.message.dto.response.MessageLogResponse;
import com.crdev.whatsapp_gateway.data.message.MessageLogEntity;
import org.springframework.stereotype.Component;

@Component
public class MessageAppMapper {

    public MessageLogResponse toResponse(MessageLogEntity entity) {
        return MessageLogResponse.builder()
                .messageKey(entity.getMessageKey())
                .tenantKey(entity.getTenantKey())
                .direction(entity.getDirection())
                .fromNumber(entity.getFromNumber())
                .toNumber(entity.getToNumber())
                .messageType(entity.getMessageType())
                .content(entity.getContent())
                .waMessageId(entity.getWaMessageId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
