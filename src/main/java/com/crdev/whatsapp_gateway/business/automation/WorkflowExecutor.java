package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import com.crdev.whatsapp_gateway.business.automation.nodes.TriggerType;
import com.crdev.whatsapp_gateway.data.automation.ConversationStateEntity;
import com.crdev.whatsapp_gateway.data.automation.ConversationStateRepository;
import com.crdev.whatsapp_gateway.data.automation.EdgeRepository;
import com.crdev.whatsapp_gateway.data.automation.NodeEntity;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Drives execution of a single workflow instance with full conversation-state support.
 *
 * <h3>Flow</h3>
 * <ol>
 *   <li>Check for a saved {@link ConversationStateEntity} for this (tenant, user, workflow).
 *       If found → restore variables and resume from {@code currentNodeKey}.</li>
 *   <li>If no saved state → check that the TRIGGER matches the current event,
 *       then start from the TRIGGER node.</li>
 *   <li>Walk nodes via {@link NodeExecutor} until:
 *       <ul>
 *         <li>No next node → workflow finished → delete saved state.</li>
 *         <li>{@code WAIT_FOR_INPUT} node reached → save state pointing to the
 *             node AFTER the WAIT node, then stop.</li>
 *         <li>MAX_STEPS reached → log error, delete state to avoid infinite loops.</li>
 *       </ul>
 *   </li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowExecutor {

    private static final int MAX_STEPS = 50;

    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final NodeExecutor nodeExecutor;
    private final ConversationStateRepository stateRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void execute(WorkflowEntity workflow, ExecutionContext ctx) {
        UUID workflowKey = workflow.getWorkflowKey();
        UUID tenantKey   = ctx.getTenantKey();
        String userId    = ctx.getUserId();

        Optional<ConversationStateEntity> savedState =
                stateRepository.findByTenantKeyAndUserIdAndWorkflowKey(tenantKey, userId, workflowKey);

        Optional<NodeEntity> startNode;

        if (savedState.isPresent()) {
            // Resume from saved state
            ConversationStateEntity state = savedState.get();
            startNode = nodeRepository.findById(state.getCurrentNodeKey());
            if (startNode.isEmpty()) {
                log.warn("[WorkflowExecutor] Saved state points to missing node {} — resetting", state.getCurrentNodeKey());
                stateRepository.delete(state);
                return;
            }
            restoreVariables(state.getVariables(), ctx);
            log.info("[WorkflowExecutor] Resuming workflow '{}' at node {} for user {} — tenant {}",
                    workflow.getName(), state.getCurrentNodeKey(), userId, tenantKey);
        } else {
            // Fresh start — validate trigger
            List<NodeEntity> triggers = nodeRepository.findByWorkflowKeyAndType(workflowKey, NodeType.TRIGGER);
            if (triggers.isEmpty()) {
                log.warn("[WorkflowExecutor] Workflow {} has no TRIGGER — skipping", workflowKey);
                return;
            }
            NodeEntity trigger = triggers.get(0);
            if (!triggerMatches(trigger, ctx)) {
                log.debug("[WorkflowExecutor] Workflow '{}' TRIGGER does not match event {} — skipping",
                        workflow.getName(), ctx.getTriggerType());
                return;
            }
            startNode = Optional.of(trigger);
            log.info("[WorkflowExecutor] Starting workflow '{}' for user {} — tenant {}",
                    workflow.getName(), userId, tenantKey);
        }

        // Walk the graph
        Optional<NodeEntity> current = startNode;
        int steps = 0;

        while (current.isPresent() && steps < MAX_STEPS) {
            NodeEntity node = current.get();

            if (node.getType() == NodeType.WAIT_FOR_INPUT) {
                // Pause: save the node AFTER the WAIT as the resume point
                Optional<NodeEntity> nextAfterWait = nodeExecutor.execute(node, ctx); // returns empty
                Optional<NodeEntity> resumeNode = nextUnconditionalOf(node);
                if (resumeNode.isPresent()) {
                    saveState(tenantKey, userId, workflowKey, resumeNode.get().getNodeKey(), ctx);
                    log.info("[WorkflowExecutor] Workflow '{}' paused at WAIT_FOR_INPUT — user {} will resume at node {}",
                            workflow.getName(), userId, resumeNode.get().getNodeKey());
                } else {
                    // No node after WAIT — just finish
                    clearState(tenantKey, userId, workflowKey);
                    log.info("[WorkflowExecutor] Workflow '{}' finished after WAIT_FOR_INPUT (no next node)",
                            workflow.getName());
                }
                return;
            }

            current = nodeExecutor.execute(node, ctx);
            steps++;
        }

        if (steps >= MAX_STEPS) {
            log.error("[WorkflowExecutor] Workflow {} reached MAX_STEPS ({}) — clearing state", workflowKey, MAX_STEPS);
        } else {
            log.info("[WorkflowExecutor] Workflow '{}' completed in {} step(s)", workflow.getName(), steps);
        }

        clearState(tenantKey, userId, workflowKey);
    }

    // --------------------------------------------------------------------- //

    private boolean triggerMatches(NodeEntity trigger, ExecutionContext ctx) {
        try {
            Map<String, String> config = objectMapper.readValue(
                    trigger.getConfig(), new TypeReference<>() {});

            String raw = config.getOrDefault("triggerType", "MESSAGE_RECEIVED").toUpperCase();
            TriggerType triggerType = TriggerType.valueOf(raw);

            if (triggerType != ctx.getTriggerType()) return false;

            if (triggerType == TriggerType.KEYWORD_EXACT) {
                String keyword = config.getOrDefault("keyword", "");
                String message = ctx.getMessage() != null ? ctx.getMessage() : "";
                return message.equalsIgnoreCase(keyword);
            }
            return true;
        } catch (Exception e) {
            log.error("[WorkflowExecutor] Error reading trigger config: {}", e.getMessage());
            return false;
        }
    }

    private Optional<NodeEntity> nextUnconditionalOf(NodeEntity node) {
        return edgeRepository.findBySourceNodeKey(node.getNodeKey()).stream()
                .filter(e -> e.getConditionValue() == null)
                .findFirst()
                .flatMap(e -> nodeRepository.findById(e.getTargetNodeKey()));
    }

    @SuppressWarnings("unchecked")
    private void restoreVariables(String variablesJson, ExecutionContext ctx) {
        try {
            Map<String, Object> vars = objectMapper.readValue(variablesJson, new TypeReference<>() {});
            ctx.getVariables().putAll(vars);
        } catch (Exception e) {
            log.warn("[WorkflowExecutor] Could not restore variables: {}", e.getMessage());
        }
    }

    private void saveState(UUID tenantKey, String userId, UUID workflowKey, UUID nextNodeKey, ExecutionContext ctx) {
        try {
            String variablesJson = objectMapper.writeValueAsString(ctx.getVariables());

            ConversationStateEntity state = stateRepository
                    .findByTenantKeyAndUserIdAndWorkflowKey(tenantKey, userId, workflowKey)
                    .map(existing -> {
                        existing.setCurrentNodeKey(nextNodeKey);
                        existing.setVariables(variablesJson);
                        existing.setUpdatedAt(LocalDateTime.now());
                        return existing;
                    })
                    .orElse(ConversationStateEntity.builder()
                            .tenantKey(tenantKey)
                            .userId(userId)
                            .workflowKey(workflowKey)
                            .currentNodeKey(nextNodeKey)
                            .variables(variablesJson)
                            .updatedAt(LocalDateTime.now())
                            .build());

            stateRepository.save(state);
        } catch (Exception e) {
            log.error("[WorkflowExecutor] Failed to save conversation state: {}", e.getMessage());
        }
    }

    private void clearState(UUID tenantKey, String userId, UUID workflowKey) {
        stateRepository.findByTenantKeyAndUserIdAndWorkflowKey(tenantKey, userId, workflowKey)
                .ifPresent(stateRepository::delete);
    }
}
