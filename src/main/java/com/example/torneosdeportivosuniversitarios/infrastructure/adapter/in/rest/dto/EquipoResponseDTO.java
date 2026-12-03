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
public class EquipoResponseDTO {
    private Long idEquipo;
    private String nombre;
    private String facultadPrograma;
    private Integer cantidadIntegrantes;
    private Integer cupoMaximoJugadores;
    private String estado;
    private LocalDateTime fechaCreacion;
}
