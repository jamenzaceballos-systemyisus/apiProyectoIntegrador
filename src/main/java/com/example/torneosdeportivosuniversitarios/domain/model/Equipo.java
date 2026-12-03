package com.example.torneosdeportivosuniversitarios.domain.model;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Equipo {
    private Long idEquipo;
    private String nombre;
    private String facultadPrograma;
    private Integer cantidadIntegrantes;
    private Integer cupoMaximoJugadores;
    private EstadoEquipo estado;
    private LocalDateTime fechaCreacion;
}
