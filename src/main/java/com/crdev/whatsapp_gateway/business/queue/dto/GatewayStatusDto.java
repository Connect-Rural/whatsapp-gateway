package com.crdev.whatsapp_gateway.business.queue.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GatewayStatusDto {

    private String messageId;
    private String status;
    private String recipient;
    private String updatedAt;
}
