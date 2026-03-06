package com.crdev.whatsapp_gateway.app.tenant.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Data
public class CreateTenantRequest {

    @NotBlank(message = "El nombre del tenant es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String name;

    @NotBlank(message = "El phoneNumberId es obligatorio")
    private String phoneNumberId;

    @NotBlank(message = "El accessToken es obligatorio")
    private String accessToken;

    @NotBlank(message = "El callbackUrl es obligatorio")
    @URL(message = "El callbackUrl debe ser una URL válida (ej: https://mi-app.com/webhook)")
    private String callbackUrl;

    @NotEmpty(message = "Debe especificar al menos un tipo de mensaje permitido")
    private List<MessageType> allowedMessageTypes;
}
