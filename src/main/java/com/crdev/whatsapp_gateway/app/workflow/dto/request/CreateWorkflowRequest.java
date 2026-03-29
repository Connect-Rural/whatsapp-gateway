package com.crdev.whatsapp_gateway.app.workflow.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Workflow completo con sus nodos y aristas (estilo n8n)")
public class CreateWorkflowRequest {

    @Schema(description = "Nombre descriptivo del workflow", example = "Saludo automático",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El nombre del workflow es obligatorio")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres")
    private String name;

    @Schema(description = "Lista de nodos del workflow. Debe incluir exactamente un nodo TRIGGER.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "El workflow debe tener al menos un nodo")
    @Valid
    private List<NodeRequest> nodes;

    @Schema(description = "Lista de aristas que conectan los nodos. Puede estar vacía si hay un único nodo.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    private List<EdgeRequest> edges;
}
