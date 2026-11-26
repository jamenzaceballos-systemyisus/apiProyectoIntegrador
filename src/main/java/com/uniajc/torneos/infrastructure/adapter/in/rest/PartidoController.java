package com.uniajc.torneos.infrastructure.adapter.in.rest;

import com.uniajc.torneos.application.port.in.RegistrarResultadoPartidoUseCase;
import com.uniajc.torneos.domain.model.Partido;
import com.uniajc.torneos.domain.model.enums.EstadoPartido;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.PartidoRequestDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.PartidoResponseDTO;
import com.uniajc.torneos.infrastructure.adapter.in.rest.dto.RegistrarResultadoDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Partidos", description = "Endpoints para la programación, consulta y registro de resultados de partidos")
@RestController
@RequestMapping("/api/partidos")
public class PartidoController {

    private final RegistrarResultadoPartidoUseCase registrarResultadoPartidoUseCase;

    public PartidoController(RegistrarResultadoPartidoUseCase registrarResultadoPartidoUseCase) {
        this.registrarResultadoPartidoUseCase = registrarResultadoPartidoUseCase;
    }

    @PostMapping
    public ResponseEntity<PartidoResponseDTO> programar(@Valid @RequestBody PartidoRequestDTO request) {
        Partido partido = Partido.builder()
                .idTorneo(request.getIdTorneo())
                .idEquipoLocal(request.getIdEquipoLocal())
                .idEquipoVisitante(request.getIdEquipoVisitante())
                .idArbitro(request.getIdArbitro())
                .fechaPartido(request.getFechaPartido())
                .build();

        Partido programado = registrarResultadoPartidoUseCase.programar(partido);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(programado));
    }

    @GetMapping
    public ResponseEntity<List<PartidoResponseDTO>> listar(
            @RequestParam(required = false) Long torneo,
            @RequestParam(required = false) Long equipo,
            @RequestParam(required = false) EstadoPartido estado) {
        List<PartidoResponseDTO> list = registrarResultadoPartidoUseCase.listar(torneo, equipo, estado).stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}/registrar-resultado")
    public ResponseEntity<PartidoResponseDTO> registrarResultado(
            @PathVariable Long id,
            @Valid @RequestBody RegistrarResultadoDTO request) {
        Partido actualizado = registrarResultadoPartidoUseCase.registrarResultado(
                id,
                request.getMarcadorLocal(),
                request.getMarcadorVisitante()
        );
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @PutMapping("/{id}/aplazar")
    public ResponseEntity<PartidoResponseDTO> aplazar(@PathVariable Long id) {
        Partido aplazado = registrarResultadoPartidoUseCase.aplazar(id);
        return ResponseEntity.ok(mapToResponse(aplazado));
    }

    private PartidoResponseDTO mapToResponse(Partido p) {
        return PartidoResponseDTO.builder()
                .idPartido(p.getIdPartido())
                .idTorneo(p.getIdTorneo())
                .idEquipoLocal(p.getIdEquipoLocal())
                .idEquipoVisitante(p.getIdEquipoVisitante())
                .idArbitro(p.getIdArbitro())
                .fechaPartido(p.getFechaPartido())
                .marcadorLocal(p.getMarcadorLocal())
                .marcadorVisitante(p.getMarcadorVisitante())
                .estado(p.getEstado() != null ? p.getEstado().name() : null)
                .build();
    }
}
