package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.RolEntity;

public class RolPersistenceMapper {

    public static Rol toDomain(RolEntity entity) {
        if (entity == null) return null;
        return Rol.builder()
                .idRol(entity.getIdRol())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .build();
    }

    public static RolEntity toEntity(Rol domain) {
        if (domain == null) return null;
        return RolEntity.builder()
                .idRol(domain.getIdRol())
                .nombre(domain.getNombre())
                .descripcion(domain.getDescripcion())
                .build();
    }
}
