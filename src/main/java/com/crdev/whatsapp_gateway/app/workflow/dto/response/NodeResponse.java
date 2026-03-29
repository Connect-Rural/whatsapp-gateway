package com.crdev.whatsapp_gateway.app.workflow.dto.response;

import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@Schema(description = "Nodo del workflow")
public class NodeResponse {

    @Schema(description = "Identificador único del nodo", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID nodeKey;

    @Schema(description = "Tipo de nodo", example = "TRIGGER")
    private NodeType type;

    @Schema(description = "Configuración JSON del nodo", example = "{\"triggerType\": \"message_received\"}")
    private String config;
}
