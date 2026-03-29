package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import com.crdev.whatsapp_gateway.data.automation.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Facade that loads active workflows for a tenant and delegates execution
 * to {@link WorkflowExecutor}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutor workflowExecutor;

    /**
     * Finds all active workflows for the given tenant and runs each one
     * against the provided {@link ExecutionContext}.
     */
    public void processForTenant(UUID tenantKey, ExecutionContext ctx) {
        List<WorkflowEntity> workflows = workflowRepository.findByTenantKeyAndActiveTrue(tenantKey);

        if (workflows.isEmpty()) {
            log.debug("[WorkflowService] No active workflows found for tenant {}", tenantKey);
            return;
        }

        log.info("[WorkflowService] Running {} workflow(s) for tenant {}", workflows.size(), tenantKey);

        for (WorkflowEntity workflow : workflows) {
            try {
                workflowExecutor.execute(workflow, ctx);
            } catch (Exception e) {
                log.error("[WorkflowService] Workflow '{}' ({}) failed for tenant {}: {}",
                        workflow.getName(), workflow.getWorkflowKey(), tenantKey, e.getMessage(), e);
                // Continue executing remaining workflows even if one fails
            }
        }
    }
}
