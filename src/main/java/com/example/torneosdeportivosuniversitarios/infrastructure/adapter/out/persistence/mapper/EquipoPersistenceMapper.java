package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.EquipoEntity;

public class EquipoPersistenceMapper {

    public static Equipo toDomain(EquipoEntity entity) {
        if (entity == null) return null;
        return Equipo.builder()
                .idEquipo(entity.getIdEquipo())
                .nombre(entity.getNombre())
                .facultadPrograma(entity.getFacultadPrograma())
                .cupoMaximoJugadores(entity.getCupoMaximoJugadores())
                .estado(entity.getEstado() != null ? EstadoEquipo.valueOf(entity.getEstado()) : null)
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }

    public static EquipoEntity toEntity(Equipo domain) {
        if (domain == null) return null;
        return EquipoEntity.builder()
                .idEquipo(domain.getIdEquipo())
                .nombre(domain.getNombre())
                .facultadPrograma(domain.getFacultadPrograma())
                .cupoMaximoJugadores(domain.getCupoMaximoJugadores())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoEquipo.ACTIVO.name())
                .fechaCreacion(domain.getFechaCreacion())
                .build();
    }
}
