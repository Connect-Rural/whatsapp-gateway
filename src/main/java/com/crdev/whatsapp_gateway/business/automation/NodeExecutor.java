package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.data.automation.EdgeEntity;
import com.crdev.whatsapp_gateway.data.automation.EdgeRepository;
import com.crdev.whatsapp_gateway.data.automation.NodeEntity;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Executes a single node and returns the next node to execute,
 * or {@link Optional#empty()} when the chain ends.
 *
 * <p>Traversal rules:
 * <ul>
 *   <li>TRIGGER  → follows the single unconditional edge (conditionValue = null).</li>
 *   <li>CONDITION → evaluates the condition and follows the edge whose conditionValue
 *                   matches the boolean result.</li>
 *   <li>ACTION   → executes the action and follows the single unconditional edge,
 *                   if one exists.</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NodeExecutor {

    private final ConditionEvaluator conditionEvaluator;
    private final ActionExecutor actionExecutor;
    private final EdgeRepository edgeRepository;
    private final NodeRepository nodeRepository;

    /**
     * @return the next {@link NodeEntity} to execute, or empty if the workflow ends here
     */
    public Optional<NodeEntity> execute(NodeEntity node, ExecutionContext ctx) {
        log.debug("[NodeExecutor] Executing node {} type={}", node.getNodeKey(), node.getType());

        return switch (node.getType()) {
            case TRIGGER       -> nextUnconditional(node.getNodeKey());
            case CONDITION     -> executeCondition(node, ctx);
            case ACTION        -> executeAction(node, ctx);
            case WAIT_FOR_INPUT -> Optional.empty(); // signals WorkflowExecutor to persist state and pause
        };
    }

    // --------------------------------------------------------------------- //

    private Optional<NodeEntity> executeCondition(NodeEntity node, ExecutionContext ctx) {
        boolean result = conditionEvaluator.evaluate(node.getConfig(), ctx);
        Optional<EdgeEntity> edge = edgeRepository.findBySourceNodeKeyAndConditionValue(node.getNodeKey(), result);
        return edge.flatMap(e -> nodeRepository.findById(e.getTargetNodeKey()));
    }

    private Optional<NodeEntity> executeAction(NodeEntity node, ExecutionContext ctx) {
        actionExecutor.execute(node.getConfig(), ctx);
        return nextUnconditional(node.getNodeKey());
    }

    private Optional<NodeEntity> nextUnconditional(UUID sourceNodeKey) {
        List<EdgeEntity> edges = edgeRepository.findBySourceNodeKey(sourceNodeKey);
        // An unconditional edge has conditionValue == null
        return edges.stream()
                .filter(e -> e.getConditionValue() == null)
                .findFirst()
                .flatMap(e -> nodeRepository.findById(e.getTargetNodeKey()));
    }
}
