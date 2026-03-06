package com.crdev.whatsapp_gateway.app.webhook.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WhatsappChangeDto {

    @JsonProperty("value")
    private WhatsappValueDto value;

    @JsonProperty("field")
    private String field;
}
