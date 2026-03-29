package com.crdev.whatsapp_gateway.data.automation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowRepository extends JpaRepository<WorkflowEntity, UUID> {

    List<WorkflowEntity> findByTenantKeyAndActiveTrue(UUID tenantKey);
}
