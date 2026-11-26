package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.ConsultarTablaPosicionesUseCase;
import com.uniajc.torneos.application.port.in.CrearTorneoUseCase;
import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.TablaPosicionesResponseDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.TorneoRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.TorneoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Torneos", description = "Endpoints de gestión y consulta de torneos universitarios")
@RestController
@RequestMapping("/api/torneos")
public class TorneoController {

    private final CrearTorneoUseCase crearTorneoUseCase;
    private final ConsultarTablaPosicionesUseCase consultarTablaPosicionesUseCase;

    public TorneoController(CrearTorneoUseCase crearTorneoUseCase,
                            ConsultarTablaPosicionesUseCase consultarTablaPosicionesUseCase) {
        this.crearTorneoUseCase = crearTorneoUseCase;
        this.consultarTablaPosicionesUseCase = consultarTablaPosicionesUseCase;
    }

    @Operation(summary = "Crear un nuevo torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<TorneoResponseDTO> crear(@Valid @RequestBody TorneoRequestDTO request) {
        Torneo torneo = Torneo.builder()
                .nombre(request.getNombre())
                .disciplina(request.getDisciplina())
                .fechaInicio(request.getFechaInicio())
                .fechaFin(request.getFechaFin())
                .build();

        Torneo creado = crearTorneoUseCase.crear(torneo);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(creado));
    }

    @Operation(summary = "Listar torneos con filtros opcionales por disciplina y estado")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<TorneoResponseDTO>> listar(
            @RequestParam(required = false) String disciplina,
            @RequestParam(required = false) EstadoTorneo estado) {
        List<TorneoResponseDTO> list = crearTorneoUseCase.listar(disciplina, estado).stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Obtener detalle de un torneo por ID")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<TorneoResponseDTO> obtenerPorId(@PathVariable Long id) {
        Torneo torneo = crearTorneoUseCase.obtenerPorId(id);
        return ResponseEntity.ok(mapToResponse(torneo));
    }

    @Operation(summary = "Actualizar torneo existente (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TorneoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody TorneoRequestDTO request) {
        Torneo torneo = Torneo.builder()
                .nombre(request.getNombre())
                .disciplina(request.getDisciplina())
                .fechaInicio(request.getFechaInicio())
                .fechaFin(request.getFechaFin())
                .build();

        Torneo actualizado = crearTorneoUseCase.actualizar(id, torneo);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @Operation(summary = "Iniciar un torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/iniciar")
    public ResponseEntity<TorneoResponseDTO> iniciar(@PathVariable Long id) {
        Torneo iniciado = crearTorneoUseCase.iniciar(id);
        return ResponseEntity.ok(mapToResponse(iniciado));
    }

    @Operation(summary = "Cerrar/finalizar un torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/cerrar")
    public ResponseEntity<TorneoResponseDTO> cerrar(@PathVariable Long id) {
        Torneo cerrado = crearTorneoUseCase.cerrar(id);
        return ResponseEntity.ok(mapToResponse(cerrado));
    }

    @Operation(summary = "Consultar tabla de posiciones calculada y cacheada del torneo")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/tabla-posiciones")
    public ResponseEntity<List<TablaPosicionesResponseDTO>> obtenerTablaPosiciones(@PathVariable Long id) {
        List<TablaPosicionesResponseDTO> tabla = consultarTablaPosicionesUseCase.consultar(id).stream()
                .map(item -> TablaPosicionesResponseDTO.builder()
                        .idEquipo(item.getIdEquipo())
                        .nombreEquipo(item.getNombreEquipo())
                        .partidosJugados(item.getPartidosJugados())
                        .partidosGanados(item.getPartidosGanados())
                        .partidosEmpatados(item.getPartidosEmpatados())
                        .partidosPerdidos(item.getPartidosPerdidos())
                        .golesFavor(item.getGolesFavor())
                        .golesContra(item.getGolesContra())
                        .diferenciaGoles(item.getDiferenciaGoles())
                        .puntos(item.getPuntos())
                        .build())
                .toList();

        return ResponseEntity.ok(tabla);
    }

    private TorneoResponseDTO mapToResponse(Torneo t) {
        return TorneoResponseDTO.builder()
                .idTorneo(t.getIdTorneo())
                .nombre(t.getNombre())
                .disciplina(t.getDisciplina())
                .fechaInicio(t.getFechaInicio())
                .fechaFin(t.getFechaFin())
                .estado(t.getEstado() != null ? t.getEstado().name() : null)
                .fechaCreacion(t.getFechaCreacion())
                .build();
    }
}
