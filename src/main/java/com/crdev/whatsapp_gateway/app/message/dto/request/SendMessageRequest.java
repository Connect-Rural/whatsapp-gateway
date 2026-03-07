package com.crdev.whatsapp_gateway.app.message.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@ValidSendMessage
@Schema(description = "Solicitud de envío de mensaje WhatsApp. Los campos requeridos varían según el tipo.")
public class SendMessageRequest {

    @Schema(description = "Número de teléfono del destinatario en formato E.164 (sin '+')",
            example = "5491112345678", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El destinatario 'to' es obligatorio")
    private String to;

    @Schema(description = "Tipo de mensaje a enviar",
            example = "TEXT", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El tipo de mensaje 'type' es obligatorio")
    private MessageType type;

    // TEXT
    @Schema(description = "[TEXT] Contenido del mensaje de texto", example = "Hola, ¿cómo estás?")
    private String text;

    // IMAGE, VIDEO, DOCUMENT, AUDIO
    @Schema(description = "[IMAGE | VIDEO | DOCUMENT | AUDIO] URL pública del archivo multimedia",
            example = "https://example.com/imagen.jpg")
    private String mediaUrl;

    @Schema(description = "[IMAGE | VIDEO | DOCUMENT] Pie de foto o descripción del archivo",
            example = "Ver adjunto")
    private String caption;

    @Schema(description = "[DOCUMENT] Nombre del archivo que verá el destinatario",
            example = "factura-001.pdf")
    private String filename;

    // TEMPLATE
    @Schema(description = "[TEMPLATE] Nombre de la plantilla aprobada en Meta",
            example = "bienvenida_v1")
    private String templateName;

    @Schema(description = "[TEMPLATE] Código de idioma de la plantilla",
            example = "es_AR")
    private String languageCode;

    @Schema(description = "[TEMPLATE] Componentes de la plantilla (header, body, buttons) según la API de Meta")
    private List<Map<String, Object>> templateComponents;

    // INTERACTIVE
    @Schema(description = "[INTERACTIVE] Objeto interactivo completo según la especificación de Meta (list, button, etc.)")
    private Map<String, Object> interactive;

    // REACTION
    @Schema(description = "[REACTION] ID del mensaje de WhatsApp al que se reacciona",
            example = "wamid.HBgL...")
    private String reactionMessageId;

    @Schema(description = "[REACTION] Emoji de la reacción", example = "👍")
    private String emoji;
}
