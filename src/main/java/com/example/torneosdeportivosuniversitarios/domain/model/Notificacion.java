package com.example.torneosdeportivosuniversitarios.domain.model;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {
    private Long idNotificacion;
    private TipoNotificacion tipo;
    private String titulo;
    private String mensaje;
    private String destinatario;
    private boolean leida;
    private Long referenciaId;
    private LocalDateTime fechaCreacion;
}
