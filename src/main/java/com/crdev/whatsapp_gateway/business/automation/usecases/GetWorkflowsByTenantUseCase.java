package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.app.workflow.dto.response.WorkflowResponse;
import com.crdev.whatsapp_gateway.business.automation.mapper.WorkflowAppMapper;
import com.crdev.whatsapp_gateway.data.automation.EdgeRepository;
import com.crdev.whatsapp_gateway.data.automation.NodeRepository;
import com.crdev.whatsapp_gateway.data.automation.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetWorkflowsByTenantUseCase {

    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final WorkflowAppMapper mapper;

    public List<WorkflowResponse> execute(UUID tenantKey) {
        return workflowRepository.findByTenantKeyAndActiveTrue(tenantKey).stream()
                .map(workflow -> {
                    var nodes = nodeRepository.findByWorkflowKey(workflow.getWorkflowKey());
                    var edges = nodes.stream()
                            .flatMap(n -> edgeRepository.findBySourceNodeKey(n.getNodeKey()).stream())
                            .toList();
                    return mapper.toResponse(workflow, nodes, edges);
                })
                .toList();
    }
}
