package com.crdev.whatsapp_gateway.business.automation.context;

import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Carries all runtime state for a single workflow execution.
 *
 * <ul>
 *   <li>{@code tenantKey}  — identifies which tenant owns this execution.</li>
 *   <li>{@code userId}     — the phone number that sent the inbound message (the "from" field).</li>
 *   <li>{@code message}    — the raw text of the inbound message.</li>
 *   <li>{@code variables}  — arbitrary key/value store for future node-to-node data passing.</li>
 * </ul>
 */
@Data
@Builder
public class ExecutionContext {

    private UUID tenantKey;

    /** Phone number of the sender (E.164 without '+', e.g. "5491112345678"). */
    private String userId;

    /** Plain text body of the inbound message. */
    private String message;

    @Builder.Default
    private Map<String, Object> variables = new HashMap<>();
}
