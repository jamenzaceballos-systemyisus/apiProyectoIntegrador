package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;

import java.util.List;
import java.util.Optional;

public interface InscripcionRepositoryPort {
    Optional<InscripcionJugador> findById(Long id);
    List<InscripcionJugador> findAll();
    List<InscripcionJugador> findByTorneoId(Long idTorneo);
    List<InscripcionJugador> findByJugadorId(Long idJugador);
    boolean existsByJugadorIdAndTorneoId(Long idJugador, Long idTorneo);
    boolean existsDorsalInEquipoAndTorneo(Long idEquipo, Long idTorneo, Integer dorsal);
    long countInscritosByEquipoAndTorneo(Long idEquipo, Long idTorneo);
    InscripcionJugador save(InscripcionJugador inscripcion);
}
