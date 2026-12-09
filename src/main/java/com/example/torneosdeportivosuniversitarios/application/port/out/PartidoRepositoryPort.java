package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;

import java.util.List;
import java.util.Optional;

public interface PartidoRepositoryPort {
    Optional<Partido> findById(Long id);
    List<Partido> findAll(Long idTorneo, Long idEquipo, EstadoPartido estado);
    List<Partido> findByTorneoIdAndEstado(Long idTorneo, EstadoPartido estado);
    boolean existsPlayedMatchesByEquipoId(Long idEquipo);
    boolean existsMatchesByEquipoId(Long idEquipo);
    Partido save(Partido partido);
}
