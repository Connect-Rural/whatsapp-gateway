package com.crdev.whatsapp_gateway.data.tenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {

    Optional<TenantEntity> findByTenantKeyAndActiveTrue(UUID tenantKey);

    Optional<TenantEntity> findByPhoneNumberIdAndActiveTrue(String phoneNumberId);
}
