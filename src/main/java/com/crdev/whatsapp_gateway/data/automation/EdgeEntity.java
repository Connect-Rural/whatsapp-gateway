package com.crdev.whatsapp_gateway.data.automation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "workflow_edges", schema = "whatsapp_gateway")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdgeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "edge_key")
    private UUID edgeKey;

    @Column(name = "source_node_key", nullable = false)
    private UUID sourceNodeKey;

    @Column(name = "target_node_key", nullable = false)
    private UUID targetNodeKey;

    /**
     * Used only on edges that leave a CONDITION node.
     * {@code true}  → this edge is followed when the condition evaluates to true.
     * {@code false} → this edge is followed when the condition evaluates to false.
     * {@code null}  → unconditional edge (used after TRIGGER and ACTION nodes).
     */
    @Column(name = "condition_value")
    private Boolean conditionValue;
}
