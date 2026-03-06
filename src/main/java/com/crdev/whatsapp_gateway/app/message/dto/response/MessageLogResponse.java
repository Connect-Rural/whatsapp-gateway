package com.crdev.whatsapp_gateway.app.message.dto.response;

import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageStatus;
import com.crdev.whatsapp_gateway.data.message.MessageType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MessageLogResponse {

    private UUID messageKey;
    private UUID tenantKey;
    private MessageDirection direction;
    private String fromNumber;
    private String toNumber;
    private MessageType messageType;
    private String content;
    private String waMessageId;
    private MessageStatus status;
    private LocalDateTime createdAt;
}
