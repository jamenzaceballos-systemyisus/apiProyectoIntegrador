package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.TorneoEntity;

public class TorneoPersistenceMapper {

    public static Torneo toDomain(TorneoEntity entity) {
        if (entity == null) return null;
        return Torneo.builder()
                .idTorneo(entity.getIdTorneo())
                .nombre(entity.getNombre())
                .disciplina(entity.getDisciplina())
                .fechaInicio(entity.getFechaInicio())
                .fechaFin(entity.getFechaFin())
                .estado(entity.getEstado() != null ? EstadoTorneo.valueOf(entity.getEstado()) : null)
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }

    public static TorneoEntity toEntity(Torneo domain) {
        if (domain == null) return null;
        return TorneoEntity.builder()
                .idTorneo(domain.getIdTorneo())
                .nombre(domain.getNombre())
                .disciplina(domain.getDisciplina())
                .fechaInicio(domain.getFechaInicio())
                .fechaFin(domain.getFechaFin())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoTorneo.PLANIFICADO.name())
                .fechaCreacion(domain.getFechaCreacion())
                .build();
    }
}
