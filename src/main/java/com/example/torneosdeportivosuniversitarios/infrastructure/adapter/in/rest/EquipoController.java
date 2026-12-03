package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarEquipoUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.EquipoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.EquipoResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JugadorResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.EquipoRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.JugadorRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipos", description = "Endpoints para la gestión de equipos deportivos")
@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final GestionarEquipoUseCase gestionarEquipoUseCase;
    private final EquipoRestMapper equipoRestMapper;
    private final JugadorRestMapper jugadorRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public EquipoController(GestionarEquipoUseCase gestionarEquipoUseCase,
                            EquipoRestMapper equipoRestMapper,
                            JugadorRestMapper jugadorRestMapper,
                            ApiResponseSupport apiResponseSupport) {
        this.gestionarEquipoUseCase = gestionarEquipoUseCase;
        this.equipoRestMapper = equipoRestMapper;
        this.jugadorRestMapper = jugadorRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @PostMapping
    public ResponseEntity<EquipoResponseDTO> crear(@Valid @RequestBody EquipoRequestDTO request) {
        Equipo creado = gestionarEquipoUseCase.crear(equipoRestMapper.toDomain(request));
        return apiResponseSupport.created(equipoRestMapper.toResponse(creado));
    }

    @GetMapping
    public ResponseEntity<List<EquipoResponseDTO>> listar() {
        List<EquipoResponseDTO> list = gestionarEquipoUseCase.listar().stream()
                .map(equipoRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(equipoRestMapper.toResponse(gestionarEquipoUseCase.obtenerPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody EquipoRequestDTO request) {
        Equipo actualizado = gestionarEquipoUseCase.actualizar(id, equipoRestMapper.toDomain(request));
        return apiResponseSupport.ok(equipoRestMapper.toResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarEquipoUseCase.eliminarOInactivar(id);
        return apiResponseSupport.noContent();
    }

    @GetMapping("/{id}/jugadores")
    public ResponseEntity<List<JugadorResponseDTO>> listarJugadores(@PathVariable Long id) {
        List<JugadorResponseDTO> jugadores = gestionarEquipoUseCase.listarJugadoresPorEquipo(id).stream()
                .map(jugadorRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(jugadores);
    }
}
