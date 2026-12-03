package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.TorneoEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.TorneoJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.TorneoPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TorneoRepositoryAdapter implements TorneoRepositoryPort {

    private final TorneoJpaRepository torneoJpaRepository;

    public TorneoRepositoryAdapter(TorneoJpaRepository torneoJpaRepository) {
        this.torneoJpaRepository = torneoJpaRepository;
    }

    @Override
    public Optional<Torneo> findById(Long id) {
        return torneoJpaRepository.findById(id).map(TorneoPersistenceMapper::toDomain);
    }

    @Override
    public List<Torneo> findAll(String disciplina, EstadoTorneo estado) {
        boolean hasDisciplina = disciplina != null && !disciplina.isBlank();
        String estadoStr = estado != null ? estado.name() : null;

        List<TorneoEntity> entities;
        if (hasDisciplina && estadoStr != null) {
            entities = torneoJpaRepository.findByDisciplinaIgnoreCaseAndEstado(disciplina.trim(), estadoStr);
        } else if (hasDisciplina) {
            entities = torneoJpaRepository.findByDisciplinaIgnoreCase(disciplina.trim());
        } else if (estadoStr != null) {
            entities = torneoJpaRepository.findByEstado(estadoStr);
        } else {
            entities = torneoJpaRepository.findAll();
        }

        return entities.stream()
                .map(TorneoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Torneo save(Torneo torneo) {
        TorneoEntity entity = TorneoPersistenceMapper.toEntity(torneo);
        TorneoEntity saved = torneoJpaRepository.save(entity);
        return TorneoPersistenceMapper.toDomain(saved);
    }

    @Override
    public boolean existsById(Long id) {
        return torneoJpaRepository.existsById(id);
    }
}
