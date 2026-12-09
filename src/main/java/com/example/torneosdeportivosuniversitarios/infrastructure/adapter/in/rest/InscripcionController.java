package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.InscribirJugadorUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.InscripcionRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.InscripcionResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.InscripcionRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.AuthenticatedUserSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Inscripciones", description = "Endpoints para la inscripción y retiro de jugadores en torneos")
@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {

    private final InscribirJugadorUseCase inscribirJugadorUseCase;
    private final InscripcionRestMapper inscripcionRestMapper;
    private final ApiResponseSupport apiResponseSupport;
    private final AuthenticatedUserSupport authenticatedUserSupport;

    public InscripcionController(InscribirJugadorUseCase inscribirJugadorUseCase,
                                 InscripcionRestMapper inscripcionRestMapper,
                                 ApiResponseSupport apiResponseSupport,
                                 AuthenticatedUserSupport authenticatedUserSupport) {
        this.inscribirJugadorUseCase = inscribirJugadorUseCase;
        this.inscripcionRestMapper = inscripcionRestMapper;
        this.apiResponseSupport = apiResponseSupport;
        this.authenticatedUserSupport = authenticatedUserSupport;
    }

    @PostMapping
    public ResponseEntity<InscripcionResponseDTO> inscribir(@Valid @RequestBody InscripcionRequestDTO request) {
        // ADMIN inscribe a cualquier jugador; ESTUDIANTE solo al jugador vinculado a su cuenta
        InscripcionJugador inscripcion = authenticatedUserSupport.hasAuthority("ROLE_ADMIN")
                ? inscribirJugadorUseCase.inscribir(request.getIdJugador(), request.getIdTorneo(), request.getDorsal())
                : inscribirJugadorUseCase.inscribirComoUsuario(request.getIdJugador(), request.getIdTorneo(),
                        request.getDorsal(), authenticatedUserSupport.getCurrentUsername());
        return apiResponseSupport.created(inscripcionRestMapper.toResponse(inscripcion));
    }

    @GetMapping
    public ResponseEntity<List<InscripcionResponseDTO>> listar() {
        List<InscripcionResponseDTO> list = inscribirJugadorUseCase.listar().stream()
                .map(inscripcionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }

    @PutMapping("/{id}/retirar")
    public ResponseEntity<InscripcionResponseDTO> retirar(@PathVariable Long id) {
        return apiResponseSupport.ok(inscripcionRestMapper.toResponse(inscribirJugadorUseCase.retirar(id)));
    }
}
