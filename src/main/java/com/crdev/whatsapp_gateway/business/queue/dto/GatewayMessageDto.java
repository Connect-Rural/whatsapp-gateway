package com.crdev.whatsapp_gateway.business.queue.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class GatewayMessageDto {

    private String id;
    private String from;
    private String type;
    private String text;
    private String mediaUrl;
    private String caption;
    private String filename;
    private String templateName;
    private Map<String, Object> interactive;
    private String reactionEmoji;
    private String reactionMessageId;
    private String receivedAt;
}
