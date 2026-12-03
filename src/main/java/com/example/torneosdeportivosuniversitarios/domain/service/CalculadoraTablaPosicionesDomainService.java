package com.example.torneosdeportivosuniversitarios.domain.service;

import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.TablaPosicionesItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Servicio de dominio puro responsable del cálculo de la tabla de posiciones
 * a partir de partidos jugados (victoria = 3 pts, empate = 1 pt, derrota = 0 pts).
 */
public class CalculadoraTablaPosicionesDomainService {

    public List<TablaPosicionesItem> calcular(List<Partido> partidosJugados, Function<Long, String> nombreEquipoResolver) {
        Map<Long, TablaPosicionesItem> tablaMap = new HashMap<>();

        for (Partido partido : partidosJugados) {
            Long idLocal = partido.getIdEquipoLocal();
            Long idVisitante = partido.getIdEquipoVisitante();

            TablaPosicionesItem localItem = tablaMap.computeIfAbsent(idLocal,
                    id -> crearItemInicial(id, nombreEquipoResolver.apply(id)));
            TablaPosicionesItem visitanteItem = tablaMap.computeIfAbsent(idVisitante,
                    id -> crearItemInicial(id, nombreEquipoResolver.apply(id)));

            int ml = partido.getMarcadorLocal() != null ? partido.getMarcadorLocal() : 0;
            int mv = partido.getMarcadorVisitante() != null ? partido.getMarcadorVisitante() : 0;

            localItem.setPartidosJugados(localItem.getPartidosJugados() + 1);
            localItem.setGolesFavor(localItem.getGolesFavor() + ml);
            localItem.setGolesContra(localItem.getGolesContra() + mv);

            visitanteItem.setPartidosJugados(visitanteItem.getPartidosJugados() + 1);
            visitanteItem.setGolesFavor(visitanteItem.getGolesFavor() + mv);
            visitanteItem.setGolesContra(visitanteItem.getGolesContra() + ml);

            if (ml > mv) {
                localItem.setPartidosGanados(localItem.getPartidosGanados() + 1);
                localItem.setPuntos(localItem.getPuntos() + 3);
                visitanteItem.setPartidosPerdidos(visitanteItem.getPartidosPerdidos() + 1);
            } else if (ml < mv) {
                visitanteItem.setPartidosGanados(visitanteItem.getPartidosGanados() + 1);
                visitanteItem.setPuntos(visitanteItem.getPuntos() + 3);
                localItem.setPartidosPerdidos(localItem.getPartidosPerdidos() + 1);
            } else {
                localItem.setPartidosEmpatados(localItem.getPartidosEmpatados() + 1);
                localItem.setPuntos(localItem.getPuntos() + 1);
                visitanteItem.setPartidosEmpatados(visitanteItem.getPartidosEmpatados() + 1);
                visitanteItem.setPuntos(visitanteItem.getPuntos() + 1);
            }
        }

        List<TablaPosicionesItem> listaFinal = new ArrayList<>(tablaMap.values());
        for (TablaPosicionesItem item : listaFinal) {
            item.setDiferenciaGoles(item.getGolesFavor() - item.getGolesContra());
        }

        Collections.sort(listaFinal);
        return listaFinal;
    }

    private TablaPosicionesItem crearItemInicial(Long idEquipo, String nombreEquipo) {
        String nombreSeguro = (nombreEquipo != null && !nombreEquipo.isBlank())
                ? nombreEquipo
                : "Equipo #" + idEquipo;

        return TablaPosicionesItem.builder()
                .idEquipo(idEquipo)
                .nombreEquipo(nombreSeguro)
                .partidosJugados(0)
                .partidosGanados(0)
                .partidosEmpatados(0)
                .partidosPerdidos(0)
                .golesFavor(0)
                .golesContra(0)
                .diferenciaGoles(0)
                .puntos(0)
                .build();
    }
}
