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
import com.crdev.whatsapp_gateway.data.tenant.TenantRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateWorkflowUseCase {

    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final TenantRepository tenantRepository;
    private final WorkflowAppMapper mapper;

    @Transactional
    public WorkflowResponse execute(UUID tenantKey, CreateWorkflowRequest request) {
        tenantRepository.findByTenantKeyAndActiveTrue(tenantKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + tenantKey));

        validateHasTrigger(request);

        // 1. Persist workflow
        WorkflowEntity workflow = workflowRepository.save(
                WorkflowEntity.builder()
                        .tenantKey(tenantKey)
                        .name(request.getName())
                        .active(true)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        // 2. Persist nodes — build ref → nodeKey map for edge resolution
        Map<String, UUID> refToKey = new HashMap<>();
        List<NodeEntity> savedNodes = new ArrayList<>();

        for (NodeRequest nr : request.getNodes()) {
            NodeEntity node = nodeRepository.save(
                    NodeEntity.builder()
                            .workflowKey(workflow.getWorkflowKey())
                            .type(nr.getType())
                            .config(nr.getConfig())
                            .build()
            );
            refToKey.put(nr.getRef(), node.getNodeKey());
            savedNodes.add(node);
        }

        // 3. Persist edges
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
