package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarRolUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.RolRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.RolResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.RolRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Roles", description = "Endpoints administrativos para la gestión de roles")
@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class RolController {

    private final GestionarRolUseCase gestionarRolUseCase;
    private final RolRestMapper rolRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public RolController(GestionarRolUseCase gestionarRolUseCase,
                         RolRestMapper rolRestMapper,
                         ApiResponseSupport apiResponseSupport) {
        this.gestionarRolUseCase = gestionarRolUseCase;
        this.rolRestMapper = rolRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @Operation(summary = "Crear un nuevo rol (Requiere ROLE_ADMIN)")
    @PostMapping
    public ResponseEntity<RolResponseDTO> crear(@Valid @RequestBody RolRequestDTO request) {
        Rol creado = gestionarRolUseCase.crear(rolRestMapper.toDomain(request));
        return apiResponseSupport.created(rolRestMapper.toResponse(creado));
    }

    @Operation(summary = "Listar todos los roles del sistema (Requiere ROLE_ADMIN)")
    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> listar() {
        List<RolResponseDTO> list = gestionarRolUseCase.listar().stream()
                .map(rolRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }

    @Operation(summary = "Obtener rol por ID (Requiere ROLE_ADMIN)")
    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(rolRestMapper.toResponse(gestionarRolUseCase.obtenerPorId(id)));
    }

    @Operation(summary = "Actualizar rol por ID (Requiere ROLE_ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody RolRequestDTO request) {
        Rol actualizado = gestionarRolUseCase.actualizar(id, rolRestMapper.toDomain(request));
        return apiResponseSupport.ok(rolRestMapper.toResponse(actualizado));
    }

    @Operation(summary = "Eliminar un rol por ID (Requiere ROLE_ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarRolUseCase.eliminar(id);
        return apiResponseSupport.noContent();
    }
}
