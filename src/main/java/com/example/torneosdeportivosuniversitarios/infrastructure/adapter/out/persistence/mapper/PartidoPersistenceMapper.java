package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.PartidoEntity;

public class PartidoPersistenceMapper {

    public static Partido toDomain(PartidoEntity entity) {
        if (entity == null) return null;
        return Partido.builder()
                .idPartido(entity.getIdPartido())
                .idTorneo(entity.getIdTorneo())
                .idEquipoLocal(entity.getIdEquipoLocal())
                .idEquipoVisitante(entity.getIdEquipoVisitante())
                .idArbitro(entity.getIdArbitro())
                .fechaPartido(entity.getFechaPartido())
                .marcadorLocal(entity.getMarcadorLocal())
                .marcadorVisitante(entity.getMarcadorVisitante())
                .estado(entity.getEstado() != null ? EstadoPartido.valueOf(entity.getEstado()) : null)
                .build();
    }

    public static PartidoEntity toEntity(Partido domain) {
        if (domain == null) return null;
        return PartidoEntity.builder()
                .idPartido(domain.getIdPartido())
                .idTorneo(domain.getIdTorneo())
                .idEquipoLocal(domain.getIdEquipoLocal())
                .idEquipoVisitante(domain.getIdEquipoVisitante())
                .idArbitro(domain.getIdArbitro())
                .fechaPartido(domain.getFechaPartido())
                .marcadorLocal(domain.getMarcadorLocal())
                .marcadorVisitante(domain.getMarcadorVisitante())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoPartido.PROGRAMADO.name())
                .build();
    }
}
