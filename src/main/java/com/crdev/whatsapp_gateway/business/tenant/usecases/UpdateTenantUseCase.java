package com.crdev.whatsapp_gateway.business.tenant.usecases;

import com.crdev.whatsapp_gateway.app.tenant.dto.request.UpdateTenantRequest;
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
public class UpdateTenantUseCase {

    private final TenantService tenantService;
    private final TenantAppMapper mapper;

    public TenantResponse execute(UUID tenantKey, UpdateTenantRequest request) {
        TenantEntity tenant = tenantService.findRawByKey(tenantKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + tenantKey));

        if (request.getName() != null) tenant.setName(request.getName());
        if (request.getPhoneNumberId() != null) tenant.setPhoneNumberId(request.getPhoneNumberId());
        if (request.getAccessToken() != null) tenant.setAccessToken(request.getAccessToken());
        if (request.getCallbackUrl() != null) tenant.setCallbackUrl(request.getCallbackUrl());
        if (request.getAllowedMessageTypes() != null) tenant.setAllowedMessageTypes(request.getAllowedMessageTypes());

        return mapper.toResponse(tenantService.save(tenant));
    }
}
