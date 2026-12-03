package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.RegistrarResultadoPartidoUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.PartidoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.PartidoResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.RegistrarResultadoDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.PartidoRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Partidos", description = "Endpoints para la programación, consulta y registro de resultados de partidos")
@RestController
@RequestMapping("/api/partidos")
public class PartidoController {

    private final RegistrarResultadoPartidoUseCase registrarResultadoPartidoUseCase;
    private final PartidoRestMapper partidoRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public PartidoController(RegistrarResultadoPartidoUseCase registrarResultadoPartidoUseCase,
                             PartidoRestMapper partidoRestMapper,
                             ApiResponseSupport apiResponseSupport) {
        this.registrarResultadoPartidoUseCase = registrarResultadoPartidoUseCase;
        this.partidoRestMapper = partidoRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @PostMapping
    public ResponseEntity<PartidoResponseDTO> programar(@Valid @RequestBody PartidoRequestDTO request) {
        Partido programado = registrarResultadoPartidoUseCase.programar(partidoRestMapper.toDomain(request));
        return apiResponseSupport.created(partidoRestMapper.toResponse(programado));
    }

    @GetMapping
    public ResponseEntity<List<PartidoResponseDTO>> listar(
            @RequestParam(required = false) Long torneo,
            @RequestParam(required = false) Long equipo,
            @RequestParam(required = false) EstadoPartido estado) {
        List<PartidoResponseDTO> list = registrarResultadoPartidoUseCase.listar(torneo, equipo, estado).stream()
                .map(partidoRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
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
        return apiResponseSupport.ok(partidoRestMapper.toResponse(actualizado));
    }

    @PutMapping("/{id}/aplazar")
    public ResponseEntity<PartidoResponseDTO> aplazar(@PathVariable Long id) {
        return apiResponseSupport.ok(partidoRestMapper.toResponse(registrarResultadoPartidoUseCase.aplazar(id)));
    }
}
