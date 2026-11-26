package com.uniajc.torneos.infrastructure.adapter.out.persistence;

import com.uniajc.torneos.application.port.out.PartidoRepositoryPort;
import com.uniajc.torneos.domain.model.Partido;
import com.uniajc.torneos.domain.model.enums.EstadoPartido;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.PartidoEntity;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa.PartidoJpaRepository;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.mapper.PartidoPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PartidoRepositoryAdapter implements PartidoRepositoryPort {

    private final PartidoJpaRepository partidoJpaRepository;

    public PartidoRepositoryAdapter(PartidoJpaRepository partidoJpaRepository) {
        this.partidoJpaRepository = partidoJpaRepository;
    }

    @Override
    public Optional<Partido> findById(Long id) {
        return partidoJpaRepository.findById(id).map(PartidoPersistenceMapper::toDomain);
    }

    @Override
    public List<Partido> findAll(Long idTorneo, Long idEquipo, EstadoPartido estado) {
        String estadoStr = estado != null ? estado.name() : null;
        return partidoJpaRepository.findByFiltros(idTorneo, idEquipo, estadoStr).stream()
                .map(PartidoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Partido> findByTorneoIdAndEstado(Long idTorneo, EstadoPartido estado) {
        String estadoStr = estado != null ? estado.name() : null;
        return partidoJpaRepository.findByIdTorneoAndEstado(idTorneo, estadoStr).stream()
                .map(PartidoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsPlayedMatchesByEquipoId(Long idEquipo) {
        return partidoJpaRepository.existsPlayedMatchesByEquipoId(idEquipo);
    }

    @Override
    public Partido save(Partido partido) {
        PartidoEntity entity = PartidoPersistenceMapper.toEntity(partido);
        PartidoEntity saved = partidoJpaRepository.save(entity);
        return PartidoPersistenceMapper.toDomain(saved);
    }
}
