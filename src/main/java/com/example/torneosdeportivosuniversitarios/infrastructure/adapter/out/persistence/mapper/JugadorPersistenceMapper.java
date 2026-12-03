package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.JugadorEntity;

public class JugadorPersistenceMapper {

    public static Jugador toDomain(JugadorEntity entity) {
        if (entity == null) return null;
        return Jugador.builder()
                .idJugador(entity.getIdJugador())
                .idEquipo(entity.getIdEquipo())
                .cedula(entity.getCedula())
                .nombres(entity.getNombres())
                .apellidos(entity.getApellidos())
                .posicion(entity.getPosicion())
                .estado(entity.getEstado() != null ? EstadoJugador.valueOf(entity.getEstado()) : null)
                .build();
    }

    public static JugadorEntity toEntity(Jugador domain) {
        if (domain == null) return null;
        return JugadorEntity.builder()
                .idJugador(domain.getIdJugador())
                .idEquipo(domain.getIdEquipo())
                .cedula(domain.getCedula())
                .nombres(domain.getNombres())
                .apellidos(domain.getApellidos())
                .posicion(domain.getPosicion())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoJugador.ACTIVO.name())
                .build();
    }
}
