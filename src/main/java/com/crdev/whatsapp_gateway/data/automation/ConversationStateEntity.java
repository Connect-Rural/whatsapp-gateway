package com.crdev.whatsapp_gateway.data.automation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Persists the "where is this user in this workflow" state so that
 * multi-step conversations can resume across separate messages.
 *
 * <p>There is at most ONE row per (tenantKey, userId, workflowKey) tuple,
 * enforced by the unique index {@code idx_conv_state_user_workflow}.
 */
@Entity
@Table(name = "conversation_states", schema = "whatsapp_gateway")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationStateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "state_key")
    private UUID stateKey;

    @Column(name = "tenant_key", nullable = false)
    private UUID tenantKey;

    /** Phone number of the user (E.164 without '+'). */
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "workflow_key", nullable = false)
    private UUID workflowKey;

    /** The node the user must visit NEXT (i.e. where execution resumes). */
    @Column(name = "current_node_key", nullable = false)
    private UUID currentNodeKey;

    /** JSON snapshot of {@code ExecutionContext.variables} at the time the state was saved. */
    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String variables = "{}";

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
