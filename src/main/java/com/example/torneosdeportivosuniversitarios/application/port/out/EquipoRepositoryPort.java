package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;

import java.util.List;
import java.util.Optional;

public interface EquipoRepositoryPort {
    Optional<Equipo> findById(Long id);
    List<Equipo> findAll();
    Equipo save(Equipo equipo);
    void deleteById(Long id);
    boolean existsById(Long id);
}
