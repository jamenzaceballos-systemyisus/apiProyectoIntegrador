package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JugadorResponseDTO {
    private Long idJugador;
    private Long idEquipo;
    private String cedula;
    private String nombres;
    private String apellidos;
    private String posicion;
    private String estado;
}
