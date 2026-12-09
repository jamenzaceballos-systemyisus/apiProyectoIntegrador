package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.RolEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.RolJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.RolPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RolRepositoryAdapter implements RolRepositoryPort {

    private final RolJpaRepository rolJpaRepository;

    public RolRepositoryAdapter(RolJpaRepository rolJpaRepository) {
        this.rolJpaRepository = rolJpaRepository;
    }

    @Override
    public Optional<Rol> findById(Long id) {
        return rolJpaRepository.findById(id).map(RolPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Rol> findByNombre(String nombre) {
        return rolJpaRepository.findByNombre(nombre).map(RolPersistenceMapper::toDomain);
    }

    @Override
    public List<Rol> findAll() {
        return rolJpaRepository.findAll().stream()
                .map(RolPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Rol save(Rol rol) {
        RolEntity entity = RolPersistenceMapper.toEntity(rol);
        RolEntity saved = rolJpaRepository.save(entity);
        return RolPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        rolJpaRepository.deleteById(id);
    }
}
