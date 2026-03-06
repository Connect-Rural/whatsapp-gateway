package com.crdev.whatsapp_gateway.business.tenant.usecases;

import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.business.tenant.mapper.TenantAppMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetAllTenantsUseCase {

    private final TenantService tenantService;
    private final TenantAppMapper mapper;

    public Page<TenantResponse> execute(Pageable pageable) {
        return tenantService.findAll(pageable).map(mapper::toResponse);
    }
}
