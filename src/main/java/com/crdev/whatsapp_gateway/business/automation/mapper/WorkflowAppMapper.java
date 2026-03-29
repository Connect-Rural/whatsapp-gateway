package com.crdev.whatsapp_gateway.business.automation.mapper;

import com.crdev.whatsapp_gateway.app.workflow.dto.response.EdgeResponse;
import com.crdev.whatsapp_gateway.app.workflow.dto.response.NodeResponse;
import com.crdev.whatsapp_gateway.app.workflow.dto.response.WorkflowResponse;
import com.crdev.whatsapp_gateway.data.automation.EdgeEntity;
import com.crdev.whatsapp_gateway.data.automation.NodeEntity;
import com.crdev.whatsapp_gateway.data.automation.WorkflowEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WorkflowAppMapper {

    public WorkflowResponse toResponse(WorkflowEntity workflow, List<NodeEntity> nodes, List<EdgeEntity> edges) {
        return WorkflowResponse.builder()
                .workflowKey(workflow.getWorkflowKey())
                .tenantKey(workflow.getTenantKey())
                .name(workflow.getName())
                .active(workflow.isActive())
                .createdAt(workflow.getCreatedAt())
                .nodes(nodes.stream().map(this::toNodeResponse).toList())
                .edges(edges.stream().map(this::toEdgeResponse).toList())
                .build();
    }

    public NodeResponse toNodeResponse(NodeEntity node) {
        return NodeResponse.builder()
                .nodeKey(node.getNodeKey())
                .type(node.getType())
                .config(node.getConfig())
                .build();
    }

    public EdgeResponse toEdgeResponse(EdgeEntity edge) {
        return EdgeResponse.builder()
                .edgeKey(edge.getEdgeKey())
                .sourceNodeKey(edge.getSourceNodeKey())
                .targetNodeKey(edge.getTargetNodeKey())
                .conditionValue(edge.getConditionValue())
                .build();
    }
}
