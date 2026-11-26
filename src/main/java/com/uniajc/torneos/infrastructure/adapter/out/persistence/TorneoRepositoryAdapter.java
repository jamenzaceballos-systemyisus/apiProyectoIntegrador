package com.uniajc.torneos.infrastructure.adapter.out.persistence;

import com.uniajc.torneos.application.port.out.TorneoRepositoryPort;
import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.TorneoEntity;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa.TorneoJpaRepository;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.mapper.TorneoPersistenceMapper;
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
        String estadoStr = estado != null ? estado.name() : null;
        return torneoJpaRepository.findByFiltros(disciplina, estadoStr).stream()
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
