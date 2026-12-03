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
public class AutomatizacionResponseDTO {
    private String tarea;
    private int registrosAfectados;
    private String estado;
    private String mensaje;
    private LocalDateTime fechaEjecucion;
}
