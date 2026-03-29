package com.crdev.whatsapp_gateway.app.workflow;

import com.crdev.whatsapp_gateway.app.exceptions.ApiErrorResponse;
import com.crdev.whatsapp_gateway.app.workflow.dto.request.CreateWorkflowRequest;
import com.crdev.whatsapp_gateway.app.workflow.dto.response.WorkflowResponse;
import com.crdev.whatsapp_gateway.business.automation.usecases.CreateWorkflowUseCase;
import com.crdev.whatsapp_gateway.business.automation.usecases.DeleteWorkflowUseCase;
import com.crdev.whatsapp_gateway.business.automation.usecases.GetWorkflowByKeyUseCase;
import com.crdev.whatsapp_gateway.business.automation.usecases.GetWorkflowsByTenantUseCase;
import com.crdev.whatsapp_gateway.business.automation.usecases.SetWorkflowActiveUseCase;
import com.crdev.whatsapp_gateway.business.automation.usecases.UpdateWorkflowUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Workflows", description = "Motor de automatización — gestión de workflows por tenant")
@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final CreateWorkflowUseCase createWorkflowUseCase;
    private final UpdateWorkflowUseCase updateWorkflowUseCase;
    private final GetWorkflowByKeyUseCase getWorkflowByKeyUseCase;
    private final GetWorkflowsByTenantUseCase getWorkflowsByTenantUseCase;
    private final SetWorkflowActiveUseCase setWorkflowActiveUseCase;
    private final DeleteWorkflowUseCase deleteWorkflowUseCase;

    @Operation(
            summary = "Crear workflow",
            description = "Crea un workflow completo con sus nodos y aristas para el tenant indicado. " +
                    "Debe incluir exactamente un nodo de tipo TRIGGER. Los refs en edges deben coincidir con los refs de nodes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Workflow creado exitosamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkflowResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<WorkflowResponse> create(
            @Parameter(description = "UUID del tenant", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @RequestParam UUID tenantKey,
            @Valid @RequestBody CreateWorkflowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createWorkflowUseCase.execute(tenantKey, request));
    }

    @Operation(summary = "Listar workflows de un tenant", description = "Retorna todos los workflows activos del tenant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de workflows")
    })
    @GetMapping
    public ResponseEntity<List<WorkflowResponse>> getByTenant(
            @Parameter(description = "UUID del tenant", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
            @RequestParam UUID tenantKey) {
        return ResponseEntity.ok(getWorkflowsByTenantUseCase.execute(tenantKey));
    }

    @Operation(
            summary = "Actualizar workflow",
            description = "Reemplaza el grafo completo del workflow (nodos y aristas) manteniendo el mismo workflowKey y tenant. " +
                    "Todos los nodos y aristas anteriores son eliminados y recreados a partir del nuevo request."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workflow actualizado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkflowResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Workflow no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{workflowKey}")
    public ResponseEntity<WorkflowResponse> update(
            @Parameter(description = "UUID del workflow", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID workflowKey,
            @Valid @RequestBody CreateWorkflowRequest request) {
        return ResponseEntity.ok(updateWorkflowUseCase.execute(workflowKey, request));
    }

    @Operation(summary = "Obtener workflow por key", description = "Retorna el workflow completo con sus nodos y aristas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workflow encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkflowResponse.class))),
            @ApiResponse(responseCode = "404", description = "Workflow no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{workflowKey}")
    public ResponseEntity<WorkflowResponse> getByKey(
            @Parameter(description = "UUID del workflow", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID workflowKey) {
        return ResponseEntity.ok(getWorkflowByKeyUseCase.execute(workflowKey));
    }

    @Operation(
            summary = "Activar / desactivar workflow",
            description = "Cambia el estado `active` del workflow. Un workflow inactivo no se ejecuta aunque lleguen mensajes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkflowResponse.class))),
            @ApiResponse(responseCode = "404", description = "Workflow no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{workflowKey}/active")
    public ResponseEntity<WorkflowResponse> setActive(
            @Parameter(description = "UUID del workflow", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID workflowKey,
            @Parameter(description = "true para activar, false para desactivar", example = "false", required = true)
            @RequestParam boolean active) {
        return ResponseEntity.ok(setWorkflowActiveUseCase.execute(workflowKey, active));
    }

    @Operation(
            summary = "Eliminar workflow",
            description = "Elimina el workflow y todos sus nodos y aristas (cascade). Esta acción es irreversible."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Workflow eliminado"),
            @ApiResponse(responseCode = "404", description = "Workflow no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{workflowKey}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "UUID del workflow", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID workflowKey) {
        deleteWorkflowUseCase.execute(workflowKey);
        return ResponseEntity.noContent().build();
    }
}
