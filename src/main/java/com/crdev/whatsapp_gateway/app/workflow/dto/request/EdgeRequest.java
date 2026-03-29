package com.crdev.whatsapp_gateway.app.workflow.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Arista que conecta dos nodos del workflow")
public class EdgeRequest {

    @Schema(description = "Ref del nodo origen (debe coincidir con un ref de nodes[])",
            example = "t1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El ref del nodo origen es obligatorio")
    private String from;

    @Schema(description = "Ref del nodo destino (debe coincidir con un ref de nodes[])",
            example = "a1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El ref del nodo destino es obligatorio")
    private String to;

    @Schema(description = """
            Valor de condición para aristas que salen de un nodo CONDITION.
            true  → se sigue cuando la condición es verdadera.
            false → se sigue cuando la condición es falsa.
            null  → arista incondicional (TRIGGER → siguiente, ACTION → siguiente).
            """,
            example = "null", nullable = true)
    private Boolean conditionValue;
}
