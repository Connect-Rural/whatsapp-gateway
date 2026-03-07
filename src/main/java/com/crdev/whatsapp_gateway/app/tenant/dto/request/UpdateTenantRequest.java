package com.crdev.whatsapp_gateway.app.tenant.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Data
@Schema(description = "Datos para actualizar un tenant. Todos los campos son opcionales excepto allowedMessageTypes.")
public class UpdateTenantRequest {

    @Schema(description = "Nuevo nombre del tenant", example = "Mi Empresa SA (actualizado)", maxLength = 100)
    @Size(min = 1, max = 100, message = "El nombre no puede estar vacío ni superar los 100 caracteres")
    private String name;

    @Schema(description = "Nuevo Phone Number ID de Meta", example = "9876543210")
    @Size(min = 1, message = "El phoneNumberId no puede estar vacío")
    private String phoneNumberId;

    @Schema(description = "Nuevo Access Token de Meta")
    @Size(min = 1, message = "El accessToken no puede estar vacío")
    private String accessToken;

    @Schema(description = "Nueva URL de callback del tenant",
            example = "https://mi-app.com/webhook/whatsapp")
    @URL(message = "El callbackUrl debe ser una URL válida (ej: https://mi-app.com/webhook)")
    private String callbackUrl;

    @Schema(description = "Nueva lista de tipos de mensaje permitidos (reemplaza la existente)",
            example = "[\"TEXT\", \"IMAGE\", \"TEMPLATE\"]")
    @NotEmpty(message = "Debe especificar al menos un tipo de mensaje permitido")
    private List<MessageType> allowedMessageTypes;
}
