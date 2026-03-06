package com.crdev.whatsapp_gateway.app.tenant.dto.request;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Data
public class UpdateTenantRequest {

    @Size(min = 1, max = 100, message = "El nombre no puede estar vacío ni superar los 100 caracteres")
    private String name;

    @Size(min = 1, message = "El phoneNumberId no puede estar vacío")
    private String phoneNumberId;

    @Size(min = 1, message = "El accessToken no puede estar vacío")
    private String accessToken;

    @URL(message = "El callbackUrl debe ser una URL válida (ej: https://mi-app.com/webhook)")
    private String callbackUrl;

    @NotEmpty(message = "Debe especificar al menos un tipo de mensaje permitido")
    private List<MessageType> allowedMessageTypes;
}
