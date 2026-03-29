package com.crdev.whatsapp_gateway.data.automation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ConversationStateRepository extends JpaRepository<ConversationStateEntity, UUID> {

    Optional<ConversationStateEntity> findByTenantKeyAndUserIdAndWorkflowKey(
            UUID tenantKey, String userId, UUID workflowKey);

    void deleteByTenantKeyAndUserIdAndWorkflowKey(
            UUID tenantKey, String userId, UUID workflowKey);
}
