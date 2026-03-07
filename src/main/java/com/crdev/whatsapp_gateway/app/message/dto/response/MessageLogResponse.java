package com.crdev.whatsapp_gateway.app.message.dto.response;

import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageStatus;
import com.crdev.whatsapp_gateway.data.message.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Registro de un mensaje en el historial")
public class MessageLogResponse {

    @Schema(description = "Identificador único del registro", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID messageKey;

    @Schema(description = "Tenant al que pertenece este mensaje", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID tenantKey;

    @Schema(description = "Dirección del mensaje", example = "OUTBOUND")
    private MessageDirection direction;

    @Schema(description = "Número de origen en formato E.164", example = "5491112345678")
    private String fromNumber;

    @Schema(description = "Número de destino en formato E.164", example = "5491187654321")
    private String toNumber;

    @Schema(description = "Tipo de mensaje", example = "TEXT")
    private MessageType messageType;

    @Schema(description = "Contenido del mensaje (texto o metadatos del media)", example = "Hola, ¿cómo estás?")
    private String content;

    @Schema(description = "ID del mensaje en la plataforma WhatsApp (wamid)", example = "wamid.HBgL...")
    private String waMessageId;

    @Schema(description = "Estado del mensaje", example = "DELIVERED")
    private MessageStatus status;

    @Schema(description = "Fecha y hora de creación del registro", example = "2026-03-06T10:15:30")
    private LocalDateTime createdAt;
}
