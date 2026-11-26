package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.GestionarJugadorUseCase;
import com.uniajc.torneos.domain.model.InscripcionJugador;
import com.uniajc.torneos.domain.model.Jugador;
import com.uniajc.torneos.domain.model.enums.EstadoJugador;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.InscripcionResponseDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.JugadorRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.JugadorResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Jugadores", description = "Endpoints para la gestión de jugadores y estudiantes")
@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {

    private final GestionarJugadorUseCase gestionarJugadorUseCase;

    public JugadorController(GestionarJugadorUseCase gestionarJugadorUseCase) {
        this.gestionarJugadorUseCase = gestionarJugadorUseCase;
    }

    @PostMapping
    public ResponseEntity<JugadorResponseDTO> crear(@Valid @RequestBody JugadorRequestDTO request) {
        Jugador jugador = Jugador.builder()
                .idEquipo(request.getIdEquipo())
                .cedula(request.getCedula())
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .posicion(request.getPosicion())
                .build();

        Jugador creado = gestionarJugadorUseCase.crear(jugador);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<JugadorResponseDTO>> listar() {
        List<JugadorResponseDTO> list = gestionarJugadorUseCase.listar().stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> obtenerPorId(@PathVariable Long id) {
        Jugador jugador = gestionarJugadorUseCase.obtenerPorId(id);
        return ResponseEntity.ok(mapToResponse(jugador));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody JugadorRequestDTO request) {
        Jugador jugador = Jugador.builder()
                .idEquipo(request.getIdEquipo())
                .cedula(request.getCedula())
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .posicion(request.getPosicion())
                .estado(request.getEstado() != null ? EstadoJugador.valueOf(request.getEstado()) : null)
                .build();

        Jugador actualizado = gestionarJugadorUseCase.actualizar(id, jugador);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarJugadorUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/inscripciones")
    public ResponseEntity<List<InscripcionResponseDTO>> listarInscripciones(@PathVariable Long id) {
        List<InscripcionResponseDTO> list = gestionarJugadorUseCase.listarInscripciones(id).stream()
                .map(this::mapInscripcionToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    private JugadorResponseDTO mapToResponse(Jugador j) {
        return JugadorResponseDTO.builder()
                .idJugador(j.getIdJugador())
                .idEquipo(j.getIdEquipo())
                .cedula(j.getCedula())
                .nombres(j.getNombres())
                .apellidos(j.getApellidos())
                .posicion(j.getPosicion())
                .estado(j.getEstado() != null ? j.getEstado().name() : null)
                .build();
    }

    private InscripcionResponseDTO mapInscripcionToResponse(InscripcionJugador i) {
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
