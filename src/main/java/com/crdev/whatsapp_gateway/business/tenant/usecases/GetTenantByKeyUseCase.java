package com.crdev.whatsapp_gateway.business.tenant.usecases;

import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.business.tenant.mapper.TenantAppMapper;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantByKeyUseCase {

    private final TenantService tenantService;
    private final TenantAppMapper mapper;

    public TenantResponse execute(UUID tenantKey) {
        TenantEntity tenant = tenantService.findByKey(tenantKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + tenantKey));
        return mapper.toResponse(tenant);
    }
}
