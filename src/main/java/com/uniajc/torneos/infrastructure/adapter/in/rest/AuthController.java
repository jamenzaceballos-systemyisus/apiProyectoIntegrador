package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.AutenticarUsuarioUseCase;
import com.uniajc.torneos.application.port.in.RegistrarUsuarioUseCase;
import com.uniajc.torneos.domain.model.Usuario;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.JwtResponseDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.LoginRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.UsuarioRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.UsuarioResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticación", description = "Endpoints de login, registro y consulta del usuario autenticado")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;

    public AuthController(RegistrarUsuarioUseCase registrarUsuarioUseCase,
                          AutenticarUsuarioUseCase autenticarUsuarioUseCase) {
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO request) {
        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();

        Usuario registrado = registrarUsuarioUseCase.registrar(usuario, request.getIdRol(), request.getIdJugador());

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(registrado));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        String token = autenticarUsuarioUseCase.autenticar(request.getUsername(), request.getPassword());
        Usuario usuario = autenticarUsuarioUseCase.obtenerUsuarioPorUsername(request.getUsername());

        JwtResponseDTO response = JwtResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .username(usuario.getUsername())
                .email(usuario.getEmail())
                .rol(usuario.getRol() != null ? usuario.getRol().getNombre() : null)
                .build();

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Usuario usuario = autenticarUsuarioUseCase.obtenerUsuarioPorUsername(username);

        return ResponseEntity.ok(mapToResponse(usuario));
    }

    private UsuarioResponseDTO mapToResponse(Usuario u) {
        return UsuarioResponseDTO.builder()
                .idUsuario(u.getIdUsuario())
                .username(u.getUsername())
                .email(u.getEmail())
                .estado(u.getEstado() != null ? u.getEstado().name() : null)
                .rol(u.getRol() != null ? u.getRol().getNombre() : null)
                .idJugador(u.getIdJugador())
                .fechaCreacion(u.getFechaCreacion())
                .build();
    }
}
