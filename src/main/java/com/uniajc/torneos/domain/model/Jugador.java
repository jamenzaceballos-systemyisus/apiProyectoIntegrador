package com.uniajc.torneos.domain.model;

import com.uniajc.torneos.domain.model.enums.EstadoJugador;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Jugador {
    private Long idJugador;
    private Long idEquipo;
    private String cedula;
    private String nombres;
    private String apellidos;
    private String posicion;
    private EstadoJugador estado;
}
