package com.crdev.whatsapp_gateway.app.tenant.dto.response;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Datos del tenant")
public class TenantResponse {

    @Schema(description = "Identificador único del tenant", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID tenantKey;

    @Schema(description = "Nombre del tenant", example = "Mi Empresa SA")
    private String name;

    @Schema(description = "appKey para usar en las llamadas a /api/messages (igual al tenantKey)",
            example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID appKey;

    @Schema(description = "Phone Number ID de la cuenta en Meta", example = "1234567890")
    private String phoneNumberId;

    @Schema(description = "URL donde se envían los eventos entrantes del tenant",
            example = "https://mi-app.com/webhook/whatsapp")
    private String callbackUrl;

    @Schema(description = "Tipos de mensaje que este tenant puede enviar",
            example = "[\"TEXT\", \"IMAGE\", \"DOCUMENT\"]")
    private List<MessageType> allowedMessageTypes;

    @Schema(description = "Indica si el tenant está activo", example = "true")
    private boolean active;

    @Schema(description = "Fecha y hora de creación del tenant", example = "2026-01-15T10:30:00")
    private LocalDateTime createdAt;
}
