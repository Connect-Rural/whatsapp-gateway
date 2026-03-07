package com.crdev.whatsapp_gateway.app.tenant;

import com.crdev.whatsapp_gateway.app.exceptions.ApiErrorResponse;
import com.crdev.whatsapp_gateway.app.tenant.dto.request.CreateTenantRequest;
import com.crdev.whatsapp_gateway.app.tenant.dto.request.UpdateTenantRequest;
import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.business.tenant.usecases.CreateTenantUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.DeleteTenantUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.GetAllTenantsUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.GetTenantByKeyUseCase;
import com.crdev.whatsapp_gateway.business.tenant.usecases.UpdateTenantUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

@Tag(name = "Tenants", description = "Gestión de tenants (cuentas WhatsApp Business)")
@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final CreateTenantUseCase createTenantUseCase;
    private final GetTenantByKeyUseCase getTenantByKeyUseCase;
    private final GetAllTenantsUseCase getAllTenantsUseCase;
    private final UpdateTenantUseCase updateTenantUseCase;
    private final DeleteTenantUseCase deleteTenantUseCase;

    @Operation(summary = "Crear tenant", description = "Registra una nueva cuenta WhatsApp Business como tenant del gateway.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tenant creado exitosamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TenantResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createTenantUseCase.execute(request));
    }

    @Operation(summary = "Listar tenants", description = "Retorna todos los tenants activos paginados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de tenants")
    })
    @GetMapping
    public ResponseEntity<Page<TenantResponse>> getAll(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(getAllTenantsUseCase.execute(pageable));
    }

    @Operation(summary = "Obtener tenant por key", description = "Retorna los datos de un tenant específico por su `tenantKey` (UUID).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tenant encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TenantResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{tenantKey}")
    public ResponseEntity<TenantResponse> getByKey(
            @Parameter(description = "UUID del tenant", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID tenantKey) {
        return ResponseEntity.ok(getTenantByKeyUseCase.execute(tenantKey));
    }

    @Operation(summary = "Actualizar tenant", description = "Actualiza los datos de un tenant. Todos los campos son opcionales excepto `allowedMessageTypes`.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tenant actualizado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TenantResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{tenantKey}")
    public ResponseEntity<TenantResponse> update(
            @Parameter(description = "UUID del tenant", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID tenantKey,
            @Valid @RequestBody UpdateTenantRequest request) {
        return ResponseEntity.ok(updateTenantUseCase.execute(tenantKey, request));
    }

    @Operation(summary = "Eliminar tenant", description = "Realiza un soft-delete del tenant (marca como inactivo).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tenant eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{tenantKey}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "UUID del tenant", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID tenantKey) {
        deleteTenantUseCase.execute(tenantKey);
        return ResponseEntity.noContent().build();
    }
}
