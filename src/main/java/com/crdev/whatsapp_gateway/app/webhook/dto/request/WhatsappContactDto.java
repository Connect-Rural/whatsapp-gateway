package com.crdev.whatsapp_gateway.app.webhook.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WhatsappContactDto {

    @JsonProperty("profile")
    private Profile profile;

    @JsonProperty("wa_id")
    private String waId;

    @Data
    public static class Profile {
        @JsonProperty("name")
        private String name;
    }
}
