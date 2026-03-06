package com.crdev.whatsapp_gateway.app.tenant.dto.response;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class TenantResponse {

    private UUID tenantKey;
    private String name;
    private UUID appKey;
    private String phoneNumberId;
    private String callbackUrl;
    private List<MessageType> allowedMessageTypes;
    private boolean active;
    private LocalDateTime createdAt;
}
