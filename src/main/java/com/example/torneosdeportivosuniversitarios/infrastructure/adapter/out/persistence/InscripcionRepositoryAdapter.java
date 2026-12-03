package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.InscripcionJugadorEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.InscripcionJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.InscripcionPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class InscripcionRepositoryAdapter implements InscripcionRepositoryPort {

    private final InscripcionJpaRepository inscripcionJpaRepository;

    public InscripcionRepositoryAdapter(InscripcionJpaRepository inscripcionJpaRepository) {
        this.inscripcionJpaRepository = inscripcionJpaRepository;
    }

    @Override
    public Optional<InscripcionJugador> findById(Long id) {
        return inscripcionJpaRepository.findById(id).map(InscripcionPersistenceMapper::toDomain);
    }

    @Override
    public List<InscripcionJugador> findAll() {
        return inscripcionJpaRepository.findAll().stream()
                .map(InscripcionPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<InscripcionJugador> findByTorneoId(Long idTorneo) {
        return inscripcionJpaRepository.findByIdTorneo(idTorneo).stream()
                .map(InscripcionPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<InscripcionJugador> findByJugadorId(Long idJugador) {
        return inscripcionJpaRepository.findByIdJugador(idJugador).stream()
                .map(InscripcionPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByJugadorIdAndTorneoId(Long idJugador, Long idTorneo) {
        return inscripcionJpaRepository.existsByIdJugadorAndIdTorneo(idJugador, idTorneo);
    }

    @Override
    public boolean existsDorsalInEquipoAndTorneo(Long idEquipo, Long idTorneo, Integer dorsal) {
        return inscripcionJpaRepository.existsDorsalInEquipoAndTorneo(idEquipo, idTorneo, dorsal);
    }

    @Override
    public long countInscritosByEquipoAndTorneo(Long idEquipo, Long idTorneo) {
        return inscripcionJpaRepository.countInscritosByEquipoAndTorneo(idEquipo, idTorneo);
    }

    @Override
    public InscripcionJugador save(InscripcionJugador inscripcion) {
        InscripcionJugadorEntity entity = InscripcionPersistenceMapper.toEntity(inscripcion);
        InscripcionJugadorEntity saved = inscripcionJpaRepository.save(entity);
        return InscripcionPersistenceMapper.toDomain(saved);
    }
}
