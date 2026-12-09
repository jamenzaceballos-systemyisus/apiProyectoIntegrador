package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.AutenticarUsuarioUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.in.RegistrarUsuarioUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JwtResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.LoginRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.UsuarioRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.AuthenticatedUserSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticación", description = "Endpoints de login, registro y consulta del usuario autenticado")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;
    private final UsuarioRestMapper usuarioRestMapper;
    private final AuthenticatedUserSupport authenticatedUserSupport;
    private final ApiResponseSupport apiResponseSupport;

    public AuthController(RegistrarUsuarioUseCase registrarUsuarioUseCase,
                          AutenticarUsuarioUseCase autenticarUsuarioUseCase,
                          UsuarioRestMapper usuarioRestMapper,
                          AuthenticatedUserSupport authenticatedUserSupport,
                          ApiResponseSupport apiResponseSupport) {
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
        this.usuarioRestMapper = usuarioRestMapper;
        this.authenticatedUserSupport = authenticatedUserSupport;
        this.apiResponseSupport = apiResponseSupport;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO request) {
        Usuario usuario = usuarioRestMapper.toDomain(request);
        boolean solicitanteEsAdmin = authenticatedUserSupport.hasAuthority("ROLE_ADMIN");
        Usuario registrado = registrarUsuarioUseCase.registrar(
                usuario, request.getIdRol(), request.getIdJugador(), solicitanteEsAdmin);
        return apiResponseSupport.created(usuarioRestMapper.toResponse(registrado));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        String token = autenticarUsuarioUseCase.autenticar(request.getUsername(), request.getPassword());
        Usuario usuario = autenticarUsuarioUseCase.obtenerUsuarioPorUsername(request.getUsername());
        return apiResponseSupport.ok(usuarioRestMapper.toJwtResponse(token, usuario));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me() {
        String username = authenticatedUserSupport.getCurrentUsername();
        Usuario usuario = autenticarUsuarioUseCase.obtenerUsuarioPorUsername(username);
        return apiResponseSupport.ok(usuarioRestMapper.toResponse(usuario));
    }
}
