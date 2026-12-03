package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.EjecutarAutomatizacionUseCase;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.AutomatizacionResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.AutomatizacionRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Automatizaciones", description = "Endpoints administrativos para ejecución manual y monitoreo de tareas programadas (Cron Jobs)")
@RestController
@RequestMapping("/api/automatizaciones")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AutomatizacionController {

    private final EjecutarAutomatizacionUseCase ejecutarAutomatizacionUseCase;
    private final AutomatizacionRestMapper automatizacionRestMapper;
    private final ApiResponseSupport apiResponseSupport;

    public AutomatizacionController(EjecutarAutomatizacionUseCase ejecutarAutomatizacionUseCase,
                                    AutomatizacionRestMapper automatizacionRestMapper,
                                    ApiResponseSupport apiResponseSupport) {
        this.ejecutarAutomatizacionUseCase = ejecutarAutomatizacionUseCase;
        this.automatizacionRestMapper = automatizacionRestMapper;
        this.apiResponseSupport = apiResponseSupport;
    }

    @Operation(summary = "Consultar el historial de últimas ejecuciones de los jobs programados (Requiere ROLE_ADMIN)")
    @GetMapping("/estado")
    public ResponseEntity<List<AutomatizacionResponseDTO>> consultarEstado() {
        List<AutomatizacionResponseDTO> ejecuciones = ejecutarAutomatizacionUseCase.consultarUltimasEjecuciones().stream()
                .map(automatizacionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(ejecuciones);
    }

    @Operation(summary = "Ejecutar manualmente el job de inicio automático de torneos (Requiere ROLE_ADMIN)")
    @PostMapping("/iniciar-torneos")
    public ResponseEntity<AutomatizacionResponseDTO> ejecutarInicioTorneos() {
        return apiResponseSupport.ok(automatizacionRestMapper.toResponse(
                ejecutarAutomatizacionUseCase.ejecutarInicioTorneos()
        ));
    }

    @Operation(summary = "Ejecutar manualmente el job de cierre automático de torneos expirados (Requiere ROLE_ADMIN)")
    @PostMapping("/cerrar-torneos")
    public ResponseEntity<AutomatizacionResponseDTO> ejecutarCierreTorneos() {
        return apiResponseSupport.ok(automatizacionRestMapper.toResponse(
                ejecutarAutomatizacionUseCase.ejecutarCierreTorneos()
        ));
    }

    @Operation(summary = "Ejecutar manualmente la limpieza preventiva de cachés en memoria (Requiere ROLE_ADMIN)")
    @PostMapping("/limpiar-cache")
    public ResponseEntity<AutomatizacionResponseDTO> ejecutarLimpiezaCache() {
        return apiResponseSupport.ok(automatizacionRestMapper.toResponse(
                ejecutarAutomatizacionUseCase.ejecutarLimpiezaCache()
        ));
    }

    @Operation(summary = "Ejecutar todas las tareas automáticas en secuencia (Requiere ROLE_ADMIN)")
    @PostMapping("/ejecutar-todo")
    public ResponseEntity<List<AutomatizacionResponseDTO>> ejecutarTodas() {
        List<AutomatizacionResponseDTO> resultados = ejecutarAutomatizacionUseCase.ejecutarTodas().stream()
                .map(automatizacionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(resultados);
    }
}
