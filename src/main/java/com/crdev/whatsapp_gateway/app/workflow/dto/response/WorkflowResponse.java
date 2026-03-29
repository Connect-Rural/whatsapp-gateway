package com.crdev.whatsapp_gateway.app.workflow.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Workflow completo con sus nodos y aristas")
public class WorkflowResponse {

    @Schema(description = "Identificador único del workflow", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID workflowKey;

    @Schema(description = "Tenant al que pertenece el workflow", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID tenantKey;

    @Schema(description = "Nombre del workflow", example = "Saludo automático")
    private String name;

    @Schema(description = "Indica si el workflow está activo y será ejecutado", example = "true")
    private boolean active;

    @Schema(description = "Fecha de creación", example = "2026-03-28T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Nodos del workflow")
    private List<NodeResponse> nodes;

    @Schema(description = "Aristas del workflow")
    private List<EdgeResponse> edges;
}
