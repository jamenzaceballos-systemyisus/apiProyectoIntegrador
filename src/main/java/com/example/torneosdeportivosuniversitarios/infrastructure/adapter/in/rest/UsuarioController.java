package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarUsuarioUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioEstadoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioRolRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioUpdateRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.UsuarioRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuarios", description = "Endpoints administrativos para la gestión de usuarios, roles y estados")
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class UsuarioController {

    private final GestionarUsuarioUseCase gestionarUsuarioUseCase;
    private final UsuarioRestMapper usuarioRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public UsuarioController(GestionarUsuarioUseCase gestionarUsuarioUseCase,
                             UsuarioRestMapper usuarioRestMapper,
                             ApiResponseSupport apiResponseSupport) {
        this.gestionarUsuarioUseCase = gestionarUsuarioUseCase;
        this.usuarioRestMapper = usuarioRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @Operation(summary = "Listar todos los usuarios registrados (Requiere ROLE_ADMIN)")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        List<UsuarioResponseDTO> usuarios = gestionarUsuarioUseCase.listar().stream()
                .map(usuarioRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(usuarios);
    }

    @Operation(summary = "Obtener detalle de un usuario por ID (Requiere ROLE_ADMIN)")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(usuarioRestMapper.toResponse(gestionarUsuarioUseCase.obtenerPorId(id)));
    }

    @Operation(summary = "Actualizar correo, contraseña, rol o jugador asociado de un usuario (Requiere ROLE_ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody UsuarioUpdateRequestDTO request) {
        Usuario actualizado = gestionarUsuarioUseCase.actualizar(
                id,
                request.getEmail(),
                request.getPassword(),
                request.getIdRol(),
                request.getIdJugador()
        );
        return apiResponseSupport.ok(usuarioRestMapper.toResponse(actualizado));
    }

    @Operation(summary = "Activar o bloquear un usuario (Requiere ROLE_ADMIN)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponseDTO> cambiarEstado(@PathVariable Long id,
                                                            @Valid @RequestBody UsuarioEstadoRequestDTO request) {
        Usuario actualizado = gestionarUsuarioUseCase.cambiarEstado(id, request.getEstado());
        return apiResponseSupport.ok(usuarioRestMapper.toResponse(actualizado));
    }

    @Operation(summary = "Cambiar el rol asignado a un usuario (Requiere ROLE_ADMIN)")
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponseDTO> cambiarRol(@PathVariable Long id,
                                                         @Valid @RequestBody UsuarioRolRequestDTO request) {
        Usuario actualizado = gestionarUsuarioUseCase.cambiarRol(id, request.getIdRol());
        return apiResponseSupport.ok(usuarioRestMapper.toResponse(actualizado));
    }

    @Operation(summary = "Eliminar un usuario por ID (Requiere ROLE_ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarUsuarioUseCase.eliminar(id);
        return apiResponseSupport.noContent();
    }
}
