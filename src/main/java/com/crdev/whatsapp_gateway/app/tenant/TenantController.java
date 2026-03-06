package com.crdev.whatsapp_gateway.app.tenant;

import com.crdev.whatsapp_gateway.app.tenant.dto.request.CreateTenantRequest;
import com.crdev.whatsapp_gateway.app.tenant.dto.request.UpdateTenantRequest;
import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.business.tenant.usecases.CreateTenantUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.DeleteTenantUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.GetAllTenantsUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.GetTenantByKeyUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.UpdateTenantUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final CreateTenantUseCase createTenantUseCase;
    private final GetTenantByKeyUseCase getTenantByKeyUseCase;
    private final GetAllTenantsUseCase getAllTenantsUseCase;
    private final UpdateTenantUseCase updateTenantUseCase;
    private final DeleteTenantUseCase deleteTenantUseCase;

    @PostMapping
    public ResponseEntity<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createTenantUseCase.execute(request));
    }

    @GetMapping
    public ResponseEntity<Page<TenantResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(getAllTenantsUseCase.execute(pageable));
    }

    @GetMapping("/{tenantKey}")
    public ResponseEntity<TenantResponse> getByKey(@PathVariable UUID tenantKey) {
        return ResponseEntity.ok(getTenantByKeyUseCase.execute(tenantKey));
    }

    @PutMapping("/{tenantKey}")
    public ResponseEntity<TenantResponse> update(@PathVariable UUID tenantKey,
                                                  @Valid @RequestBody UpdateTenantRequest request) {
        return ResponseEntity.ok(updateTenantUseCase.execute(tenantKey, request));
    }

    @DeleteMapping("/{tenantKey}")
    public ResponseEntity<Void> delete(@PathVariable UUID tenantKey) {
        deleteTenantUseCase.execute(tenantKey);
        return ResponseEntity.noContent().build();
    }
}
