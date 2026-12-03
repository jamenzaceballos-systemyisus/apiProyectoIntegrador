package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;

import java.util.List;
import java.util.Optional;

public interface JugadorRepositoryPort {
    Optional<Jugador> findById(Long id);
    List<Jugador> findAll();
    List<Jugador> findByEquipoId(Long idEquipo);
    Optional<Jugador> findByCedula(String cedula);
    boolean existsByCedula(String cedula);
    long countByEquipoIdAndEstado(Long idEquipo, EstadoJugador estado);
    Jugador save(Jugador jugador);
    void deleteById(Long id);
    boolean existsById(Long id);
}
