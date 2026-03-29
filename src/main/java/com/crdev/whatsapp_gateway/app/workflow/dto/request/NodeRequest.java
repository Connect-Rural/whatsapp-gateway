package com.crdev.whatsapp_gateway.app.workflow.dto.request;

import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Definición de un nodo del workflow")
public class NodeRequest {

    @Schema(description = "Referencia local usada en los edges para conectar nodos (ej: 't1', 'c1', 'a1'). No se persiste.",
            example = "t1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "La referencia del nodo es obligatoria")
    private String ref;

    @Schema(description = "Tipo de nodo: TRIGGER | CONDITION | ACTION",
            example = "TRIGGER", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El tipo de nodo es obligatorio")
    private NodeType type;

    @Schema(description = """
            Configuración JSON del nodo según su tipo.
            TRIGGER:   {"triggerType": "message_received"}
            CONDITION: {"operator": "contains", "keyword": "hola"}
            ACTION:    {"actionType": "SEND_MESSAGE", "messageType": "TEXT", "text": "Hola!"}
            """,
            example = "{\"triggerType\": \"message_received\"}",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El config del nodo es obligatorio")
    private String config;
}
