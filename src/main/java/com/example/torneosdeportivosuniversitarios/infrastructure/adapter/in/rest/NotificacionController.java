package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarNotificacionUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.NotificacionRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.NotificacionResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper.NotificacionRestMapper;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.ApiResponseSupport;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support.AuthenticatedUserSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Notificaciones", description = "Endpoints para la consulta, registro y gestión de notificaciones del sistema")
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final GestionarNotificacionUseCase gestionarNotificacionUseCase;
    private final NotificacionRestMapper notificacionRestMapper;
    private final AuthenticatedUserSupport authenticatedUserSupport;
    private final ApiResponseSupport apiResponseSupport;

    public NotificacionController(GestionarNotificacionUseCase gestionarNotificacionUseCase,
                                  NotificacionRestMapper notificacionRestMapper,
                                  AuthenticatedUserSupport authenticatedUserSupport,
                                  ApiResponseSupport apiResponseSupport) {
        this.gestionarNotificacionUseCase = gestionarNotificacionUseCase;
        this.notificacionRestMapper = notificacionRestMapper;
        this.authenticatedUserSupport = authenticatedUserSupport;
        this.apiResponseSupport = apiResponseSupport;
    }

    @Operation(summary = "Crear una notificación manual (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<NotificacionResponseDTO> crear(@Valid @RequestBody NotificacionRequestDTO request) {
        Notificacion creada = gestionarNotificacionUseCase.registrar(notificacionRestMapper.toDomain(request));
        return apiResponseSupport.created(notificacionRestMapper.toResponse(creada));
    }

    @Operation(summary = "Listar notificaciones con filtros opcionales por tipo y estado de lectura")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<NotificacionResponseDTO>> listar(
            @RequestParam(required = false) TipoNotificacion tipo,
            @RequestParam(required = false) Boolean leida) {
        List<NotificacionResponseDTO> lista = gestionarNotificacionUseCase.listar(tipo, leida).stream()
                .map(notificacionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(lista);
    }

    @Operation(summary = "Listar las notificaciones dirigidas al usuario autenticado")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-notificaciones")
    public ResponseEntity<List<NotificacionResponseDTO>> listarMias() {
        String username = authenticatedUserSupport.getCurrentUsername();
        List<NotificacionResponseDTO> lista = gestionarNotificacionUseCase.listarPorDestinatario(username).stream()
                .map(notificacionRestMapper::toResponse)
                .toList();
        return apiResponseSupport.okList(lista);
    }

    @Operation(summary = "Obtener una notificación por ID")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<NotificacionResponseDTO> obtenerPorId(@PathVariable Long id) {
        return apiResponseSupport.ok(notificacionRestMapper.toResponse(gestionarNotificacionUseCase.obtenerPorId(id)));
    }

    @Operation(summary = "Marcar una notificación como leída")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}/leer")
    public ResponseEntity<NotificacionResponseDTO> marcarComoLeida(@PathVariable Long id) {
        return apiResponseSupport.ok(notificacionRestMapper.toResponse(gestionarNotificacionUseCase.marcarComoLeida(id)));
    }

    @Operation(summary = "Marcar todas las notificaciones del usuario autenticado como leídas")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/leer-todas")
    public ResponseEntity<Map<String, Object>> marcarTodasComoLeidas() {
        String username = authenticatedUserSupport.getCurrentUsername();
        int actualizadas = gestionarNotificacionUseCase.marcarTodasComoLeidas(username);
        return apiResponseSupport.ok(Map.of(
                "destinatario", username,
                "notificacionesActualizadas", actualizadas
        ));
    }

    @Operation(summary = "Eliminar una notificación por ID (Requiere ROLE_ADMIN)")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gestionarNotificacionUseCase.eliminar(id);
        return apiResponseSupport.noContent();
    }
}
