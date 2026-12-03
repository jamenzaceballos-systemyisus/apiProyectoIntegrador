package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.TablaPosicionesItem;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TablaPosicionesResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TorneoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.TorneoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TorneoRestMapper {

    public Torneo toDomain(TorneoRequestDTO request) {
        return Torneo.builder()
                .nombre(request.getNombre())
                .disciplina(request.getDisciplina())
                .fechaInicio(request.getFechaInicio())
                .fechaFin(request.getFechaFin())
                .build();
    }

    public TorneoResponseDTO toResponse(Torneo torneo) {
        return TorneoResponseDTO.builder()
                .idTorneo(torneo.getIdTorneo())
                .nombre(torneo.getNombre())
                .disciplina(torneo.getDisciplina())
                .fechaInicio(torneo.getFechaInicio())
                .fechaFin(torneo.getFechaFin())
                .estado(torneo.getEstado() != null ? torneo.getEstado().name() : null)
                .fechaCreacion(torneo.getFechaCreacion())
                .build();
    }

    public TablaPosicionesResponseDTO toTablaResponse(TablaPosicionesItem item) {
        return TablaPosicionesResponseDTO.builder()
                .idEquipo(item.getIdEquipo())
                .nombreEquipo(item.getNombreEquipo())
                .partidosJugados(item.getPartidosJugados())
                .partidosGanados(item.getPartidosGanados())
                .partidosEmpatados(item.getPartidosEmpatados())
                .partidosPerdidos(item.getPartidosPerdidos())
                .golesFavor(item.getGolesFavor())
                .golesContra(item.getGolesContra())
                .diferenciaGoles(item.getDiferenciaGoles())
                .puntos(item.getPuntos())
                .build();
    }
}
