package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.ConsultarTablaPosicionesUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.in.CrearTorneoUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TablaPosicionesResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TorneoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TorneoResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.TorneoRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
    private final TorneoRestMapper torneoRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public TorneoController(CrearTorneoUseCase crearTorneoUseCase,
                            ConsultarTablaPosicionesUseCase consultarTablaPosicionesUseCase,
                            TorneoRestMapper torneoRestMapper,
                            ApiResponseSupport apiResponseSupport) {
        this.crearTorneoUseCase = crearTorneoUseCase;
        this.consultarTablaPosicionesUseCase = consultarTablaPosicionesUseCase;
        this.torneoRestMapper = torneoRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @Operation(summary = "Crear un nuevo torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<TorneoResponseDTO> crear(@Valid @RequestBody TorneoRequestDTO request) {
        Torneo creado = crearTorneoUseCase.crear(torneoRestMapper.toDomain(request));
        return apiResponseSupport.created(torneoRestMapper.toResponse(creado));
    }

    @Operation(summary = "Listar torneos con filtros opcionales por disciplina y estado")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<TorneoResponseDTO>> listar(
            @RequestParam(required = false) String disciplina,
            @RequestParam(required = false) EstadoTorneo estado) {
        List<TorneoResponseDTO> list = crearTorneoUseCase.listar(disciplina, estado).stream()
                .map(torneoRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(list);
    }

    @Operation(summary = "Obtener detalle de un torneo por ID")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<TorneoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(torneoRestMapper.toResponse(crearTorneoUseCase.obtenerPorId(id)));
    }

    @Operation(summary = "Actualizar torneo existente (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TorneoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody TorneoRequestDTO request) {
        Torneo actualizado = crearTorneoUseCase.actualizar(id, torneoRestMapper.toDomain(request));
        return apiResponseSupport.ok(torneoRestMapper.toResponse(actualizado));
    }

    @Operation(summary = "Iniciar un torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/iniciar")
    public ResponseEntity<TorneoResponseDTO> iniciar(@PathVariable Long id) {
        return apiResponseSupport.ok(torneoRestMapper.toResponse(crearTorneoUseCase.iniciar(id)));
    }

    @Operation(summary = "Cerrar/finalizar un torneo (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/cerrar")
    public ResponseEntity<TorneoResponseDTO> cerrar(@PathVariable Long id) {
        return apiResponseSupport.ok(torneoRestMapper.toResponse(crearTorneoUseCase.cerrar(id)));
    }

    @Operation(summary = "Consultar tabla de posiciones calculada y cacheada del torneo")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/tabla-posiciones")
    public ResponseEntity<List<TablaPosicionesResponseDTO>> obtenerTablaPosiciones(@PathVariable Long id) {
        List<TablaPosicionesResponseDTO> tabla = consultarTablaPosicionesUseCase.consultar(id).stream()
                .map(torneoRestMapper::toTablaResponse)
                .toList();
        return apiResponseSupport.okList(tabla);
    }
}
