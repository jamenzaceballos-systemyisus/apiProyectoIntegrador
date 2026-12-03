package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.JugadorEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.JugadorJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.JugadorPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JugadorRepositoryAdapter implements JugadorRepositoryPort {

    private final JugadorJpaRepository jugadorJpaRepository;

    public JugadorRepositoryAdapter(JugadorJpaRepository jugadorJpaRepository) {
        this.jugadorJpaRepository = jugadorJpaRepository;
    }

    @Override
    public Optional<Jugador> findById(Long id) {
        return jugadorJpaRepository.findById(id).map(JugadorPersistenceMapper::toDomain);
    }

    @Override
    public List<Jugador> findAll() {
        return jugadorJpaRepository.findAll().stream()
                .map(JugadorPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Jugador> findByEquipoId(Long idEquipo) {
        return jugadorJpaRepository.findByIdEquipo(idEquipo).stream()
                .map(JugadorPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Jugador> findByCedula(String cedula) {
        return jugadorJpaRepository.findByCedula(cedula).map(JugadorPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByCedula(String cedula) {
        return jugadorJpaRepository.existsByCedula(cedula);
    }

    @Override
    public long countByEquipoIdAndEstado(Long idEquipo, EstadoJugador estado) {
        String estadoStr = estado != null ? estado.name() : EstadoJugador.ACTIVO.name();
        return jugadorJpaRepository.countByIdEquipoAndEstado(idEquipo, estadoStr);
    }

    @Override
    public Jugador save(Jugador jugador) {
        JugadorEntity entity = JugadorPersistenceMapper.toEntity(jugador);
        JugadorEntity saved = jugadorJpaRepository.save(entity);
        return JugadorPersistenceMapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jugadorJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jugadorJpaRepository.existsById(id);
    }
}
