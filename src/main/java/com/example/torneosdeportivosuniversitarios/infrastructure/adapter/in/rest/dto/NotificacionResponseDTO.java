package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionResponseDTO {
    private Long idNotificacion;
    private String tipo;
    private String titulo;
    private String mensaje;
    private String destinatario;
    private boolean leida;
    private Long referenciaId;
    private LocalDateTime fechaCreacion;
}
