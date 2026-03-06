package com.crdev.whatsapp_gateway.app.message.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@ValidSendMessage
public class SendMessageRequest {

    @NotBlank(message = "El destinatario 'to' es obligatorio")
    private String to;

    @NotNull(message = "El tipo de mensaje 'type' es obligatorio")
    private MessageType type;

    // TEXT
    private String text;

    // IMAGE, VIDEO, DOCUMENT, AUDIO
    private String mediaUrl;
    private String caption;
    private String filename;

    // TEMPLATE
    private String templateName;
    private String languageCode;
    private List<Map<String, Object>> templateComponents;

    // INTERACTIVE
    private Map<String, Object> interactive;

    // REACTION
    private String reactionMessageId;
    private String emoji;
}
