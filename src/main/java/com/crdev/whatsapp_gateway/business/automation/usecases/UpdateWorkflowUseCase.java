package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.app.workflow.dto.request.CreateWorkflowRequest;
import com.crdev.whatsapp_gateway.app.workflow.dto.request.EdgeRequest;
import com.crdev.whatsapp_gateway.app.workflow.dto.request.NodeRequest;
import com.crdev.whatsapp_gateway.app.workflow.dto.response.WorkflowResponse;
import com.crdev.whatsapp_gateway.business.automation.mapper.WorkflowAppMapper;
import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import com.crdev.whatsapp_gateway.data.automation.EdgeEntity;
import com.crdev.whatsapp_gateway.data.automation.EdgeRepository;
import com.crdev.whatsapp_gateway.data.automation.NodeEntity;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import com.crdev.whatsapp_gateway.data.automation.WorkflowRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Replaces the full graph of an existing workflow (n8n-style PUT).
 * Keeps the workflow_key and tenant unchanged; drops all previous
 * nodes and edges and re-creates them from the incoming request.
 */
@Component
@RequiredArgsConstructor
public class UpdateWorkflowUseCase {

    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final WorkflowAppMapper mapper;

    @Transactional
    public WorkflowResponse execute(UUID workflowKey, CreateWorkflowRequest request) {
        WorkflowEntity workflow = workflowRepository.findById(workflowKey)
                .orElseThrow(() -> new EntityNotFoundException("Workflow no encontrado: " + workflowKey));

        validateHasTrigger(request);

        // Update metadata
        workflow.setName(request.getName());
        workflowRepository.save(workflow);

        // Drop existing nodes (edges cascade via DB ON DELETE CASCADE)
        List<NodeEntity> oldNodes = nodeRepository.findByWorkflowKey(workflowKey);
        oldNodes.forEach(n -> {
            edgeRepository.findBySourceNodeKey(n.getNodeKey()).forEach(e -> edgeRepository.deleteById(e.getEdgeKey()));
        });
        // Also delete edges where this node is the target
        oldNodes.forEach(n -> nodeRepository.deleteById(n.getNodeKey()));

        // Re-create nodes
        Map<String, UUID> refToKey = new HashMap<>();
        List<NodeEntity> savedNodes = new ArrayList<>();

        for (NodeRequest nr : request.getNodes()) {
            NodeEntity node = nodeRepository.save(
                    NodeEntity.builder()
                            .workflowKey(workflowKey)
                            .type(nr.getType())
                            .config(nr.getConfig())
                            .build()
            );
            refToKey.put(nr.getRef(), node.getNodeKey());
            savedNodes.add(node);
        }

        // Re-create edges
        List<EdgeEntity> savedEdges = new ArrayList<>();
        if (request.getEdges() != null) {
            for (EdgeRequest er : request.getEdges()) {
                UUID sourceKey = refToKey.get(er.getFrom());
                UUID targetKey = refToKey.get(er.getTo());

                if (sourceKey == null) throw new IllegalArgumentException("Edge 'from' ref desconocido: " + er.getFrom());
                if (targetKey == null) throw new IllegalArgumentException("Edge 'to' ref desconocido: " + er.getTo());

                savedEdges.add(edgeRepository.save(
                        EdgeEntity.builder()
                                .sourceNodeKey(sourceKey)
                                .targetNodeKey(targetKey)
                                .conditionValue(er.getConditionValue())
                                .build()
                ));
            }
        }

        return mapper.toResponse(workflow, savedNodes, savedEdges);
    }

    private void validateHasTrigger(CreateWorkflowRequest request) {
        boolean hasTrigger = request.getNodes().stream()
                .anyMatch(n -> NodeType.TRIGGER == n.getType());
        if (!hasTrigger) {
            throw new IllegalArgumentException("El workflow debe tener exactamente un nodo de tipo TRIGGER");
        }
    }
}
