package com.uniajc.torneos.application.services;

import com.uniajc.torneos.application.port.in.ConsultarTablaPosicionesUseCase;
import com.uniajc.torneos.application.port.out.EquipoRepositoryPort;
import com.uniajc.torneos.application.port.out.PartidoRepositoryPort;
import com.uniajc.torneos.application.port.out.TorneoRepositoryPort;
import com.uniajc.torneos.domain.exception.RecursoNoEncontradoException;
import com.uniajc.torneos.domain.model.Equipo;
import com.uniajc.torneos.domain.model.Partido;
import com.uniajc.torneos.domain.model.TablaPosicionesItem;
import com.uniajc.torneos.domain.model.enums.EstadoPartido;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class ConsultarTablaPosicionesService implements ConsultarTablaPosicionesUseCase {

    private final TorneoRepositoryPort torneoRepository;
    private final PartidoRepositoryPort partidoRepository;
    private final EquipoRepositoryPort equipoRepository;

    public ConsultarTablaPosicionesService(TorneoRepositoryPort torneoRepository,
                                           PartidoRepositoryPort partidoRepository,
                                           EquipoRepositoryPort equipoRepository) {
        this.torneoRepository = torneoRepository;
        this.partidoRepository = partidoRepository;
        this.equipoRepository = equipoRepository;
    }

    @Override
    @Cacheable(value = "tablaPosiciones", key = "#idTorneo")
    public List<TablaPosicionesItem> consultar(Long idTorneo) {
        if (!torneoRepository.existsById(idTorneo)) {
            throw new RecursoNoEncontradoException("Torneo con id " + idTorneo + " no encontrado.");
        }

        // Obtener solo partidos con estado JUGADO para el torneo
        List<Partido> partidosJugados = partidoRepository.findByTorneoIdAndEstado(idTorneo, EstadoPartido.JUGADO);

        Map<Long, TablaPosicionesItem> tablaMap = new HashMap<>();

        for (Partido partido : partidosJugados) {
            Long idLocal = partido.getIdEquipoLocal();
            Long idVisitante = partido.getIdEquipoVisitante();

            TablaPosicionesItem localItem = tablaMap.computeIfAbsent(idLocal, id -> crearItemInicial(id));
            TablaPosicionesItem visitanteItem = tablaMap.computeIfAbsent(idVisitante, id -> crearItemInicial(id));

            int ml = partido.getMarcadorLocal() != null ? partido.getMarcadorLocal() : 0;
            int mv = partido.getMarcadorVisitante() != null ? partido.getMarcadorVisitante() : 0;

            localItem.setPartidosJugados(localItem.getPartidosJugados() + 1);
            localItem.setGolesFavor(localItem.getGolesFavor() + ml);
            localItem.setGolesContra(localItem.getGolesContra() + mv);

            visitanteItem.setPartidosJugados(visitanteItem.getPartidosJugados() + 1);
            visitanteItem.setGolesFavor(visitanteItem.getGolesFavor() + mv);
            visitanteItem.setGolesContra(visitanteItem.getGolesContra() + ml);

            if (ml > mv) {
                // Victoria local
                localItem.setPartidosGanados(localItem.getPartidosGanados() + 1);
                localItem.setPuntos(localItem.getPuntos() + 3);
                visitanteItem.setPartidosPerdidos(visitanteItem.getPartidosPerdidos() + 1);
            } else if (ml < mv) {
                // Victoria visitante
                visitanteItem.setPartidosGanados(visitanteItem.getPartidosGanados() + 1);
                visitanteItem.setPuntos(visitanteItem.getPuntos() + 3);
                localItem.setPartidosPerdidos(localItem.getPartidosPerdidos() + 1);
            } else {
                // Empate
                localItem.setPartidosEmpatados(localItem.getPartidosEmpatados() + 1);
                localItem.setPuntos(localItem.getPuntos() + 1);
                visitanteItem.setPartidosEmpatados(visitanteItem.getPartidosEmpatados() + 1);
                visitanteItem.setPuntos(visitanteItem.getPuntos() + 1);
            }
        }

        // Calcular diferencias de goles y ordenar
        List<TablaPosicionesItem> listaFinal = new ArrayList<>(tablaMap.values());
        for (TablaPosicionesItem item : listaFinal) {
            item.setDiferenciaGoles(item.getGolesFavor() - item.getGolesContra());
        }

        Collections.sort(listaFinal);
        return listaFinal;
    }

    private TablaPosicionesItem crearItemInicial(Long idEquipo) {
        String nombre = equipoRepository.findById(idEquipo)
                .map(Equipo::getNombre)
                .orElse("Equipo #" + idEquipo);

        return TablaPosicionesItem.builder()
                .idEquipo(idEquipo)
                .nombreEquipo(nombre)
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
