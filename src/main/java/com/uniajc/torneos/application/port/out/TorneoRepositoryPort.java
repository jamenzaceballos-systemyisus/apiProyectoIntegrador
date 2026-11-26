package com.uniajc.torneos.application.port.out;

import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;

import java.util.List;
import java.util.Optional;

public interface TorneoRepositoryPort {
    Optional<Torneo> findById(Long id);
    List<Torneo> findAll(String disciplina, EstadoTorneo estado);
    Torneo save(Torneo torneo);
    boolean existsById(Long id);
}
