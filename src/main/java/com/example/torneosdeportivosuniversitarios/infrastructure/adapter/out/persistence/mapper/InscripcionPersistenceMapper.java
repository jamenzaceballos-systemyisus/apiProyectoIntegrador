package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoInscripcion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.InscripcionJugadorEntity;

public class InscripcionPersistenceMapper {

    public static InscripcionJugador toDomain(InscripcionJugadorEntity entity) {
        if (entity == null) return null;
        return InscripcionJugador.builder()
                .idInscripcion(entity.getIdInscripcion())
                .idJugador(entity.getIdJugador())
                .idTorneo(entity.getIdTorneo())
                .dorsal(entity.getDorsal())
                .fechaInscripcion(entity.getFechaInscripcion())
                .estado(entity.getEstado() != null ? EstadoInscripcion.valueOf(entity.getEstado()) : null)
                .build();
    }

    public static InscripcionJugadorEntity toEntity(InscripcionJugador domain) {
        if (domain == null) return null;
        return InscripcionJugadorEntity.builder()
                .idInscripcion(domain.getIdInscripcion())
                .idJugador(domain.getIdJugador())
                .idTorneo(domain.getIdTorneo())
                .dorsal(domain.getDorsal())
                .fechaInscripcion(domain.getFechaInscripcion())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoInscripcion.INSCRITO.name())
                .build();
    }
}
