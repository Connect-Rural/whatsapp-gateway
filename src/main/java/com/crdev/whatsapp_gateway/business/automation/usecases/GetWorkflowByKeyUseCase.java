package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.app.workflow.dto.response.WorkflowResponse;
import com.crdev.whatsapp_gateway.business.automation.mapper.WorkflowAppMapper;
import com.crdev.whatsapp_gateway.data.automation.EdgeRepository;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import com.crdev.whatsapp_gateway.data.automation.WorkflowRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetWorkflowByKeyUseCase {

    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final WorkflowAppMapper mapper;

    public WorkflowResponse execute(UUID workflowKey) {
        WorkflowEntity workflow = workflowRepository.findById(workflowKey)
                .orElseThrow(() -> new EntityNotFoundException("Workflow no encontrado: " + workflowKey));

        var nodes = nodeRepository.findByWorkflowKey(workflowKey);
        var edges = nodes.stream()
                .flatMap(n -> edgeRepository.findBySourceNodeKey(n.getNodeKey()).stream())
                .toList();

        return mapper.toResponse(workflow, nodes, edges);
    }
}
