package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.EquipoEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.EquipoJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.EquipoPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EquipoRepositoryAdapter implements EquipoRepositoryPort {

    private final EquipoJpaRepository equipoJpaRepository;

    public EquipoRepositoryAdapter(EquipoJpaRepository equipoJpaRepository) {
        this.equipoJpaRepository = equipoJpaRepository;
    }

    @Override
    public Optional<Equipo> findById(Long id) {
        return equipoJpaRepository.findById(id).map(EquipoPersistenceMapper::toDomain);
    }

    @Override
    public List<Equipo> findAll() {
        return equipoJpaRepository.findAll().stream()
                .map(EquipoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Equipo save(Equipo equipo) {
        EquipoEntity entity = EquipoPersistenceMapper.toEntity(equipo);
        EquipoEntity saved = equipoJpaRepository.save(entity);
        return EquipoPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        equipoJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return equipoJpaRepository.existsById(id);
    }
}
