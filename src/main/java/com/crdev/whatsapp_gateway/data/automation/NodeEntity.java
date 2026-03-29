package com.crdev.whatsapp_gateway.data.automation;

import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "workflow_nodes", schema = "whatsapp_gateway")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "node_key")
    private UUID nodeKey;

    @Column(name = "workflow_key", nullable = false)
    private UUID workflowKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NodeType type;

    /**
     * JSON string with node-specific configuration.
     *
     * TRIGGER example:
     *   {"triggerType": "message_received"}
     *
     * CONDITION example:
     *   {"operator": "contains", "keyword": "hola"}
     *
     * ACTION example:
     *   {"actionType": "SEND_MESSAGE", "messageType": "TEXT", "text": "Hola! ¿En qué te puedo ayudar?"}
     */
    @Column(columnDefinition = "TEXT")
    private String config;
}
