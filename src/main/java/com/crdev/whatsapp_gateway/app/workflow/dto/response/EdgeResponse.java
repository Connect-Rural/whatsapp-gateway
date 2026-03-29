package com.crdev.whatsapp_gateway.app.workflow.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@Schema(description = "Arista del workflow")
public class EdgeResponse {

    @Schema(description = "Identificador único de la arista", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID edgeKey;

    @Schema(description = "Node key del nodo origen", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID sourceNodeKey;

    @Schema(description = "Node key del nodo destino", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID targetNodeKey;

    @Schema(description = "Valor de condición (null = incondicional, true/false = rama)", example = "null", nullable = true)
    private Boolean conditionValue;
}
