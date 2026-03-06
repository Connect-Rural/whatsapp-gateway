package com.crdev.whatsapp_gateway.business.tenant.usecases;

import com.crdev.whatsapp_gateway.app.tenant.dto.request.CreateTenantRequest;
import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.business.tenant.mapper.TenantAppMapper;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class CreateTenantUseCase {

    private final TenantService tenantService;
    private final TenantAppMapper mapper;

    public TenantResponse execute(CreateTenantRequest request) {
        TenantEntity tenant = TenantEntity.builder()
                .name(request.getName())
                .phoneNumberId(request.getPhoneNumberId())
                .accessToken(request.getAccessToken())
                .callbackUrl(request.getCallbackUrl())
                .allowedMessageTypes(request.getAllowedMessageTypes())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        return mapper.toResponse(tenantService.save(tenant));
    }
}
