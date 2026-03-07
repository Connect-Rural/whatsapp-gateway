package com.crdev.whatsapp_gateway.app.tenant.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Data
@Schema(description = "Datos para registrar un nuevo tenant")
public class CreateTenantRequest {

    @Schema(description = "Nombre del tenant", example = "Mi Empresa SA", maxLength = 100)
    @NotBlank(message = "El nombre del tenant es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @Schema(description = "Phone Number ID de la cuenta WhatsApp Business en Meta", example = "1234567890")
    @NotBlank(message = "El phoneNumberId es obligatorio")
    private String phoneNumberId;

    @Schema(description = "Access Token permanente de la cuenta WhatsApp Business en Meta")
    @NotBlank(message = "El accessToken es obligatorio")
    private String accessToken;

    @Schema(description = "URL donde el gateway enviará los eventos entrantes del tenant",
            example = "https://mi-app.com/webhook/whatsapp")
    @NotBlank(message = "El callbackUrl es obligatorio")
    @URL(message = "El callbackUrl debe ser una URL válida (ej: https://mi-app.com/webhook)")
    private String callbackUrl;

    @Schema(description = "Tipos de mensaje que este tenant puede enviar",
            example = "[\"TEXT\", \"IMAGE\", \"DOCUMENT\"]")
    @NotEmpty(message = "Debe especificar al menos un tipo de mensaje permitido")
    private List<MessageType> allowedMessageTypes;
}
