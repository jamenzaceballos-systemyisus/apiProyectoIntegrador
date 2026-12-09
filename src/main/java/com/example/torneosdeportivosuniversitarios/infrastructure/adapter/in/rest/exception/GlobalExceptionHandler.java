package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.exception;

import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.InscripcionDuplicadaException;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.torneosdeportivosuniversitarios.domain.exception.TorneoNoDisponibleException;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoEncontrado(NoSuchElementException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(CupoExcedidoException.class)
    public ResponseEntity<ErrorResponseDTO> handleCupoExcedido(CupoExcedidoException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Cupo excedido", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(InscripcionDuplicadaException.class)
    public ResponseEntity<ErrorResponseDTO> handleInscripcionDuplicada(InscripcionDuplicadaException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Inscripción duplicada", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(TorneoNoDisponibleException.class)
    public ResponseEntity<ErrorResponseDTO> handleTorneoNoDisponible(TorneoNoDisponibleException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Torneo no disponible", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDTO> handleReglaNegocio(IllegalStateException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Violación de regla de negocio", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflicto de integridad de datos",
                "La operación viola una restricción de la base de datos (por ejemplo, el registro tiene datos relacionados).",
                request.getRequestURI(), null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Parámetro inválido", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Error de validación", "Los datos enviados contienen errores", request.getRequestURI(), errores);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Acceso denegado", "No posee los permisos requeridos para acceder a este recurso.", request.getRequestURI(), null);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDTO> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Credenciales inválidas", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneralException(Exception ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", ex.getMessage(), request.getRequestURI(), null);
    }

    private ResponseEntity<ErrorResponseDTO> buildErrorResponse(HttpStatus status, String error, String message, String path, Map<String, String> validaciones) {
        ErrorResponseDTO dto = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(path)
                .validaciones(validaciones)
                .build();
        return ResponseEntity.status(status).body(dto);
    }
}
