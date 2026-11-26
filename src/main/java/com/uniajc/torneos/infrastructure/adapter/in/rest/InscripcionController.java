package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.InscribirJugadorUseCase;
import com.uniajc.torneos.domain.model.InscripcionJugador;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.InscripcionRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.InscripcionResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Inscripciones", description = "Endpoints para la inscripción y retiro de jugadores en torneos")
@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {

    private final InscribirJugadorUseCase inscribirJugadorUseCase;

    public InscripcionController(InscribirJugadorUseCase inscribirJugadorUseCase) {
        this.inscribirJugadorUseCase = inscribirJugadorUseCase;
    }

    @PostMapping
    public ResponseEntity<InscripcionResponseDTO> inscribir(@Valid @RequestBody InscripcionRequestDTO request) {
        InscripcionJugador inscripcion = inscribirJugadorUseCase.inscribir(
                request.getIdJugador(),
                request.getIdTorneo(),
                request.getDorsal()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(inscripcion));
    }

    @GetMapping
    public ResponseEntity<List<InscripcionResponseDTO>> listar() {
        List<InscripcionResponseDTO> list = inscribirJugadorUseCase.listar().stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}/retirar")
    public ResponseEntity<InscripcionResponseDTO> retirar(@PathVariable Long id) {
        InscripcionJugador retirada = inscribirJugadorUseCase.retirar(id);
        return ResponseEntity.ok(mapToResponse(retirada));
    }

    private InscripcionResponseDTO mapToResponse(InscripcionJugador i) {
        return InscripcionResponseDTO.builder()
                .idInscripcion(i.getIdInscripcion())
                .idJugador(i.getIdJugador())
                .idTorneo(i.getIdTorneo())
                .dorsal(i.getDorsal())
                .fechaInscripcion(i.getFechaInscripcion())
                .estado(i.getEstado() != null ? i.getEstado().name() : null)
                .build();
    }
}
