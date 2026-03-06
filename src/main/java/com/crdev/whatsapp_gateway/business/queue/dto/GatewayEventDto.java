package com.crdev.whatsapp_gateway.business.queue.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class GatewayEventDto implements Serializable {

    private String tenantKey;
    private String callbackUrl;
    private String event;
    private String timestamp;
    private GatewayMessageDto message;
    private GatewayStatusDto status;
}
