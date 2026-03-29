package com.crdev.whatsapp_gateway.data.automation;

import com.crdev.whatsapp_gateway.business.automation.nodes.NodeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NodeRepository extends JpaRepository<NodeEntity, UUID> {

    List<NodeEntity> findByWorkflowKey(UUID workflowKey);

    List<NodeEntity> findByWorkflowKeyAndType(UUID workflowKey, NodeType type);
}
