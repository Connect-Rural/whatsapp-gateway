package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import com.crdev.whatsapp_gateway.data.automation.NodeEntity;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Drives execution of a single workflow instance.
 *
 * <p>Algorithm:
 * <ol>
 *   <li>Find the TRIGGER node for the workflow.</li>
 *   <li>Walk the graph node-by-node via {@link NodeExecutor} until no next node exists.</li>
 *   <li>Guard against cycles with a max-steps limit.</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowExecutor {

    /** Safety limit — prevents infinite loops in misconfigured graphs. */
    private static final int MAX_STEPS = 50;

    private final NodeRepository nodeRepository;
    private final NodeExecutor nodeExecutor;

    public void execute(WorkflowEntity workflow, ExecutionContext ctx) {
        log.info("[WorkflowExecutor] Starting workflow '{}' ({}) for tenant {}",
                workflow.getName(), workflow.getWorkflowKey(), ctx.getTenantKey());

        List<NodeEntity> triggers = nodeRepository.findByWorkflowKeyAndType(workflow.getWorkflowKey(), NodeType.TRIGGER);
        if (triggers.isEmpty()) {
            log.warn("[WorkflowExecutor] Workflow {} has no TRIGGER node — skipping", workflow.getWorkflowKey());
            return;
        }

        Optional<NodeEntity> current = Optional.of(triggers.get(0));
        int steps = 0;

        while (current.isPresent() && steps < MAX_STEPS) {
            current = nodeExecutor.execute(current.get(), ctx);
            steps++;
        }

        if (steps >= MAX_STEPS) {
            log.error("[WorkflowExecutor] Workflow {} reached MAX_STEPS limit ({}) — possible cycle detected",
                    workflow.getWorkflowKey(), MAX_STEPS);
        } else {
            log.info("[WorkflowExecutor] Workflow '{}' completed in {} step(s)", workflow.getName(), steps);
        }
    }
}
