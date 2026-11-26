package com.uniajc.torneos.application.port.out;

import com.uniajc.torneos.domain.model.Rol;

import java.util.List;
import java.util.Optional;

public interface RolRepositoryPort {
    Optional<Rol> findById(Long id);
    Optional<Rol> findByNombre(String nombre);
    List<Rol> findAll();
    Rol save(Rol rol);
    void deleteById(Long id);
}
