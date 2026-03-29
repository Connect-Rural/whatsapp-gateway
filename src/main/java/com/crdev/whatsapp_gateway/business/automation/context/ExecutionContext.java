package com.crdev.whatsapp_gateway.business.automation.context;

import com.crdev.whatsapp_gateway.business.automation.nodes.TriggerType;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Carries all runtime state for a single workflow execution.
 *
 * <ul>
 *   <li>{@code tenantKey}    — identifies which tenant owns this execution.</li>
 *   <li>{@code triggerType}  — the event type that started this execution.</li>
 *   <li>{@code userId}       — phone number of the sender / recipient.</li>
 *   <li>{@code message}      — raw text of the inbound message (null for status events).</li>
 *   <li>{@code messageStatus}— delivery status string (DELIVERED, READ, FAILED) for status events.</li>
 *   <li>{@code variables}    — arbitrary key/value store for node-to-node data passing.</li>
 * </ul>
 */
@Data
@Builder
public class ExecutionContext {

    private UUID tenantKey;

    private TriggerType triggerType;

    /** Phone number of the sender (E.164 without '+', e.g. "5491112345678"). */
    private String userId;

    /** Plain text body of the inbound message. Null for MESSAGE_STATUS_UPDATED events. */
    private String message;

    /** Delivery status (DELIVERED | READ | FAILED). Only set for MESSAGE_STATUS_UPDATED events. */
    private String messageStatus;

    @Builder.Default
    private Map<String, Object> variables = new HashMap<>();
}
