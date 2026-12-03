package com.example.torneosdeportivosuniversitarios.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TablaPosicionesItem implements Comparable<TablaPosicionesItem> {
    private Long idEquipo;
    private String nombreEquipo;
    private int partidosJugados;
    private int partidosGanados;
    private int partidosEmpatados;
    private int partidosPerdidos;
    private int golesFavor;
    private int golesContra;
    private int diferenciaGoles;
    private int puntos;

    @Override
    public int compareTo(TablaPosicionesItem o) {
        // 1. Puntos (descendente)
        int comparePuntos = Integer.compare(o.puntos, this.puntos);
        if (comparePuntos != 0) return comparePuntos;

        // 2. Diferencia de goles (descendente)
        int compareDif = Integer.compare(o.diferenciaGoles, this.diferenciaGoles);
        if (compareDif != 0) return compareDif;

        // 3. Goles a favor (descendente)
        int compareGf = Integer.compare(o.golesFavor, this.golesFavor);
        if (compareGf != 0) return compareGf;

        // 4. Nombre equipo (ascendente)
        return this.nombreEquipo.compareToIgnoreCase(o.nombreEquipo);
    }
}
