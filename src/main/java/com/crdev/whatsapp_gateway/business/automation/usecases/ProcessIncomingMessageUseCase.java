package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.business.automation.WorkflowService;
import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Entry point for the automation engine triggered by inbound WhatsApp messages.
 *
 * <p>Called by {@code WhatsappEventConsumer} for every {@code MESSAGE_RECEIVED} event.
 * Builds an {@link ExecutionContext} from the event payload and delegates to
 * {@link WorkflowService} to evaluate and run all matching workflows.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessIncomingMessageUseCase {

    private static final String EVENT_MESSAGE_RECEIVED = "MESSAGE_RECEIVED";

    private final WorkflowService workflowService;

    public void execute(GatewayEventDto event) {
        if (!EVENT_MESSAGE_RECEIVED.equals(event.getEvent())) {
            return;
        }

        if (event.getMessage() == null) {
            log.warn("[ProcessIncomingMessageUseCase] MESSAGE_RECEIVED event for tenant {} has no message payload — skipping", event.getTenantKey());
            return;
        }

        UUID tenantKey;
        try {
            tenantKey = UUID.fromString(event.getTenantKey());
        } catch (IllegalArgumentException e) {
            log.error("[ProcessIncomingMessageUseCase] Invalid tenantKey '{}' — skipping", event.getTenantKey());
            return;
        }

        ExecutionContext ctx = ExecutionContext.builder()
                .tenantKey(tenantKey)
                .userId(event.getMessage().getFrom())
                .message(event.getMessage().getText())
                .build();

        log.info("[ProcessIncomingMessageUseCase] Processing inbound message from {} for tenant {}", ctx.getUserId(), tenantKey);

        workflowService.processForTenant(tenantKey, ctx);
    }
}
