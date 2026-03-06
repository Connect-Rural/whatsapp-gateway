package com.crdev.whatsapp_gateway.data.message;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface MessageLogRepository extends JpaRepository<MessageLogEntity, UUID>,
        JpaSpecificationExecutor<MessageLogEntity> {

    Page<MessageLogEntity> findByTenantKeyOrderByCreatedAtDesc(UUID tenantKey, Pageable pageable);

    boolean existsByWaMessageId(String waMessageId);
}
