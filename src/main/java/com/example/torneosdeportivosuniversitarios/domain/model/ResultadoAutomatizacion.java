package com.example.torneosdeportivosuniversitarios.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoAutomatizacion {
    private String tarea;
    private int registrosAfectados;
    private String estado;
    private String mensaje;
    private LocalDateTime fechaEjecucion;
}
