package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.UsuarioEntity;

public class UsuarioPersistenceMapper {

    public static Usuario toDomain(UsuarioEntity entity) {
        if (entity == null) return null;
        return Usuario.builder()
                .idUsuario(entity.getIdUsuario())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .estado(entity.getEstado() != null ? EstadoUsuario.valueOf(entity.getEstado()) : null)
                .rol(RolPersistenceMapper.toDomain(entity.getRol()))
                .idJugador(entity.getIdJugador())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }

    public static UsuarioEntity toEntity(Usuario domain) {
        if (domain == null) return null;
        return UsuarioEntity.builder()
                .idUsuario(domain.getIdUsuario())
                .username(domain.getUsername())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : EstadoUsuario.ACTIVO.name())
                .rol(RolPersistenceMapper.toEntity(domain.getRol()))
                .idJugador(domain.getIdJugador())
                .fechaCreacion(domain.getFechaCreacion())
                .build();
    }
}
