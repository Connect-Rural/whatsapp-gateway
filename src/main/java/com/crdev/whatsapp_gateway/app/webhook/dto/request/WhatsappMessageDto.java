package com.crdev.whatsapp_gateway.app.webhook.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class WhatsappMessageDto {

    @JsonProperty("from")
    private String from;

    @JsonProperty("id")
    private String id;

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("type")
    private String type;

    @JsonProperty("text")
    private WhatsappTextDto text;

    @JsonProperty("image")
    private WhatsappMediaDto image;

    @JsonProperty("video")
    private WhatsappMediaDto video;

    @JsonProperty("audio")
    private WhatsappMediaDto audio;

    @JsonProperty("document")
    private WhatsappMediaDto document;

    @JsonProperty("interactive")
    private Map<String, Object> interactive;

    @JsonProperty("reaction")
    private WhatsappReactionDto reaction;

    @Data
    public static class WhatsappTextDto {
        @JsonProperty("body")
        private String body;
    }

    @Data
    public static class WhatsappMediaDto {
        @JsonProperty("id")
        private String id;
        @JsonProperty("mime_type")
        private String mimeType;
        @JsonProperty("sha256")
        private String sha256;
        @JsonProperty("caption")
        private String caption;
        @JsonProperty("filename")
        private String filename;
    }

    @Data
    public static class WhatsappReactionDto {
        @JsonProperty("message_id")
        private String messageId;
        @JsonProperty("emoji")
        private String emoji;
    }
}
