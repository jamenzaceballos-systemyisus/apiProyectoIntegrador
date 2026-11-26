package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.GestionarEquipoUseCase;
import com.uniajc.torneos.domain.model.Equipo;
import com.uniajc.torneos.domain.model.Jugador;
import com.uniajc.torneos.domain.model.enums.EstadoEquipo;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.EquipoRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.EquipoResponseDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.JugadorResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipos", description = "Endpoints para la gestión de equipos deportivos")
@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final GestionarEquipoUseCase gestionarEquipoUseCase;

    public EquipoController(GestionarEquipoUseCase gestionarEquipoUseCase) {
        this.gestionarEquipoUseCase = gestionarEquipoUseCase;
    }

    @PostMapping
    public ResponseEntity<EquipoResponseDTO> crear(@Valid @RequestBody EquipoRequestDTO request) {
        Equipo equipo = Equipo.builder()
                .nombre(request.getNombre())
                .facultadPrograma(request.getFacultadPrograma())
                .cupoMaximoJugadores(request.getCupoMaximoJugadores())
                .build();

        Equipo creado = gestionarEquipoUseCase.crear(equipo);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<EquipoResponseDTO>> listar() {
        List<EquipoResponseDTO> list = gestionarEquipoUseCase.listar().stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> obtenerPorId(@PathVariable Long id) {
        Equipo equipo = gestionarEquipoUseCase.obtenerPorId(id);
        return ResponseEntity.ok(mapToResponse(equipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody EquipoRequestDTO request) {
        Equipo equipo = Equipo.builder()
                .nombre(request.getNombre())
                .facultadPrograma(request.getFacultadPrograma())
                .cupoMaximoJugadores(request.getCupoMaximoJugadores())
                .estado(request.getEstado() != null ? EstadoEquipo.valueOf(request.getEstado()) : null)
                .build();

        Equipo actualizado = gestionarEquipoUseCase.actualizar(id, equipo);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarEquipoUseCase.eliminarOInactivar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/jugadores")
    public ResponseEntity<List<JugadorResponseDTO>> listarJugadores(@PathVariable Long id) {
        List<JugadorResponseDTO> jugadores = gestionarEquipoUseCase.listarJugadoresPorEquipo(id).stream()
                .map(this::mapJugadorToResponse)
                .toList();
        return ResponseEntity.ok(jugadores);
    }

    private EquipoResponseDTO mapToResponse(Equipo e) {
        return EquipoResponseDTO.builder()
                .idEquipo(e.getIdEquipo())
                .nombre(e.getNombre())
                .facultadPrograma(e.getFacultadPrograma())
                .cantidadIntegrantes(e.getCantidadIntegrantes())
                .cupoMaximoJugadores(e.getCupoMaximoJugadores())
                .estado(e.getEstado() != null ? e.getEstado().name() : null)
                .fechaCreacion(e.getFechaCreacion())
                .build();
    }

    private JugadorResponseDTO mapJugadorToResponse(Jugador j) {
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
}
