package com.crdev.whatsapp_gateway.business.tenant.usecases;

import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteTenantUseCase {

    private final TenantService tenantService;

    public void execute(UUID tenantKey) {
        TenantEntity tenant = tenantService.findRawByKey(tenantKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + tenantKey));
        tenant.setActive(false);
        tenantService.save(tenant);
    }
}
