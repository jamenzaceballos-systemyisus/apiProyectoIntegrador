package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.GestionarRolUseCase;
import com.uniajc.torneos.domain.model.Rol;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.RolRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.RolResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

    public RolController(GestionarRolUseCase gestionarRolUseCase) {
        this.gestionarRolUseCase = gestionarRolUseCase;
    }

    @Operation(summary = "Crear un nuevo rol (Requiere ROLE_ADMIN)")
    @PostMapping
    public ResponseEntity<RolResponseDTO> crear(@Valid @RequestBody RolRequestDTO request) {
        Rol rol = Rol.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .build();
        Rol creado = gestionarRolUseCase.crear(rol);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(creado));
    }

    @Operation(summary = "Listar todos los roles del sistema (Requiere ROLE_ADMIN)")
    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> listar() {
        List<RolResponseDTO> list = gestionarRolUseCase.listar().stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Obtener rol por ID (Requiere ROLE_ADMIN)")
    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDTO> obtenerPorId(@PathVariable Long id) {
        Rol rol = gestionarRolUseCase.obtenerPorId(id);
        return ResponseEntity.ok(mapToResponse(rol));
    }

    @Operation(summary = "Actualizar rol por ID (Requiere ROLE_ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody RolRequestDTO request) {
        Rol rol = Rol.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .build();
        Rol actualizado = gestionarRolUseCase.actualizar(id, rol);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @Operation(summary = "Eliminar un rol por ID (Requiere ROLE_ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarRolUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private RolResponseDTO mapToResponse(Rol r) {
        return RolResponseDTO.builder()
                .idRol(r.getIdRol())
                .nombre(r.getNombre())
                .descripcion(r.getDescripcion())
                .build();
    }
}
