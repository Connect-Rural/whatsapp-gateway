package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.business.automation.WorkflowService;
import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.business.automation.nodes.TriggerType;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Entry point for the automation engine.
 *
 * <p>Handles two event types:
 * <ul>
 *   <li>{@code MESSAGE_RECEIVED}       — builds context with message text,
 *       fires {@link TriggerType#MESSAGE_RECEIVED} and {@link TriggerType#KEYWORD_EXACT} workflows.</li>
 *   <li>{@code MESSAGE_STATUS_UPDATED} — builds context with delivery status,
 *       fires {@link TriggerType#MESSAGE_STATUS_UPDATED} workflows.</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessIncomingMessageUseCase {

    private final WorkflowService workflowService;

    public void execute(GatewayEventDto event) {
        UUID tenantKey = parseTenantKey(event.getTenantKey());
        if (tenantKey == null) return;

        switch (event.getEvent()) {
            case "MESSAGE_RECEIVED"       -> handleMessageReceived(event, tenantKey);
            case "MESSAGE_STATUS_UPDATED" -> handleStatusUpdated(event, tenantKey);
            default -> { /* otros eventos ignorados */ }
        }
    }

    // --------------------------------------------------------------------- //

    private void handleMessageReceived(GatewayEventDto event, UUID tenantKey) {
        if (event.getMessage() == null) {
            log.warn("[ProcessIncomingMessageUseCase] MESSAGE_RECEIVED sin payload de mensaje — tenant: {}", tenantKey);
            return;
        }

        // MESSAGE_RECEIVED workflows (includes KEYWORD_EXACT — WorkflowExecutor filters by keyword)
        ExecutionContext ctx = ExecutionContext.builder()
                .tenantKey(tenantKey)
                .triggerType(TriggerType.MESSAGE_RECEIVED)
                .userId(event.getMessage().getFrom())
                .message(event.getMessage().getText())
                .build();

        log.info("[ProcessIncomingMessageUseCase] MESSAGE_RECEIVED de {} — tenant: {}", ctx.getUserId(), tenantKey);
        workflowService.processForTenant(tenantKey, ctx);

        // Also run KEYWORD_EXACT workflows with their own trigger type
        ExecutionContext ctxKeyword = ExecutionContext.builder()
                .tenantKey(tenantKey)
                .triggerType(TriggerType.KEYWORD_EXACT)
                .userId(event.getMessage().getFrom())
                .message(event.getMessage().getText())
                .build();

        workflowService.processForTenant(tenantKey, ctxKeyword);
    }

    private void handleStatusUpdated(GatewayEventDto event, UUID tenantKey) {
        if (event.getStatus() == null) {
            log.warn("[ProcessIncomingMessageUseCase] MESSAGE_STATUS_UPDATED sin payload de status — tenant: {}", tenantKey);
            return;
        }

        ExecutionContext ctx = ExecutionContext.builder()
                .tenantKey(tenantKey)
                .triggerType(TriggerType.MESSAGE_STATUS_UPDATED)
                .userId(event.getStatus().getRecipient())
                .messageStatus(event.getStatus().getStatus())
                .build();

        log.info("[ProcessIncomingMessageUseCase] MESSAGE_STATUS_UPDATED status={} recipient={} — tenant: {}",
                ctx.getMessageStatus(), ctx.getUserId(), tenantKey);
        workflowService.processForTenant(tenantKey, ctx);
    }

    private UUID parseTenantKey(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            log.error("[ProcessIncomingMessageUseCase] tenantKey inválido '{}' — ignorando evento", raw);
            return null;
        }
    }
}
