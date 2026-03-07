package com.crdev.whatsapp_gateway.app.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Respuesta de error estándar de la API")
public record ApiErrorResponse(

        @Schema(description = "Timestamp del error", example = "2026-03-06T10:15:30.123")
        String timestamp,

        @Schema(description = "Código HTTP del error", example = "400")
        int status,

        @Schema(description = "Descripción del código HTTP", example = "Bad Request")
        String error,

        @Schema(description = "Mensaje descriptivo del error", example = "Error de validación en el cuerpo de la petición")
        String message,

        @Schema(description = "Detalle de campos con errores de validación (opcional)")
        Map<String, String> details
) {
}
