package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarJugadorUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.InscripcionResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JugadorRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JugadorResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.InscripcionRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.JugadorRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.AuthenticatedUserSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Jugadores", description = "Endpoints para la gestión de jugadores y estudiantes")
@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {

    private final GestionarJugadorUseCase gestionarJugadorUseCase;
    private final JugadorRestMapper jugadorRestMapper;
    private final InscripcionRestMapper inscripcionRestMapper;
    private final ApiResponseSupport apiResponseSupport;
    private final AuthenticatedUserSupport authenticatedUserSupport;

    public JugadorController(GestionarJugadorUseCase gestionarJugadorUseCase,
                             JugadorRestMapper jugadorRestMapper,
                             InscripcionRestMapper inscripcionRestMapper,
                             ApiResponseSupport apiResponseSupport,
                             AuthenticatedUserSupport authenticatedUserSupport) {
        this.gestionarJugadorUseCase = gestionarJugadorUseCase;
        this.jugadorRestMapper = jugadorRestMapper;
        this.inscripcionRestMapper = inscripcionRestMapper;
        this.apiResponseSupport = apiResponseSupport;
        this.authenticatedUserSupport = authenticatedUserSupport;
    }

    @PostMapping
    public ResponseEntity<JugadorResponseDTO> crear(@Valid @RequestBody JugadorRequestDTO request) {
        Jugador jugador = jugadorRestMapper.toDomain(request);
        // ADMIN crea cualquier jugador; ESTUDIANTE crea su propio jugador y queda vinculado a su cuenta
        Jugador creado = authenticatedUserSupport.hasAuthority("ROLE_ADMIN")
                ? gestionarJugadorUseCase.crear(jugador)
                : gestionarJugadorUseCase.crearParaUsuario(jugador, authenticatedUserSupport.getCurrentUsername());
        return apiResponseSupport.created(jugadorRestMapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<JugadorResponseDTO>> listar() {
        List<JugadorResponseDTO> list = gestionarJugadorUseCase.listar().stream()
                .map(jugadorRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(jugadorRestMapper.toResponse(gestionarJugadorUseCase.obtenerPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody JugadorRequestDTO request) {
        Jugador actualizado = gestionarJugadorUseCase.actualizar(id, jugadorRestMapper.toDomain(request));
        return apiResponseSupport.ok(jugadorRestMapper.toResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarJugadorUseCase.eliminar(id);
        return apiResponseSupport.noContent();
    }

    @GetMapping("/{id}/inscripciones")
    public ResponseEntity<List<InscripcionResponseDTO>> listarInscripciones(@PathVariable Long id) {
        List<InscripcionResponseDTO> list = gestionarJugadorUseCase.listarInscripciones(id).stream()
                .map(inscripcionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }
}
