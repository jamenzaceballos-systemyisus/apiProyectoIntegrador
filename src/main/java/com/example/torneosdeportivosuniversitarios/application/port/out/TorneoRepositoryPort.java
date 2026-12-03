package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;

import java.util.List;
import java.util.Optional;

public interface TorneoRepositoryPort {
    Optional<Torneo> findById(Long id);
    List<Torneo> findAll(String disciplina, EstadoTorneo estado);
    Torneo save(Torneo torneo);
    boolean existsById(Long id);
}
