package com.crdev.whatsapp_gateway.business.tenant;

import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import com.crdev.whatsapp_gateway.data.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantEntity save(TenantEntity tenant) {
        return tenantRepository.save(tenant);
    }

    public Optional<TenantEntity> findByKey(UUID tenantKey) {
        return tenantRepository.findByTenantKeyAndActiveTrue(tenantKey);
    }

    public Optional<TenantEntity> findByPhoneNumberId(String phoneNumberId) {
        return tenantRepository.findByPhoneNumberIdAndActiveTrue(phoneNumberId);
    }

    public Page<TenantEntity> findAll(Pageable pageable) {
        return tenantRepository.findAll(pageable);
    }

    public Optional<TenantEntity> findRawByKey(UUID tenantKey) {
        return tenantRepository.findById(tenantKey);
    }
}
