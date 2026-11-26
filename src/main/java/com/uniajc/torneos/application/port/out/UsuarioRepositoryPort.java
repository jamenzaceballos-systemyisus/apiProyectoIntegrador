package com.uniajc.torneos.application.port.out;

import com.uniajc.torneos.domain.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Optional<Usuario> findById(Long id);
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByEmail(String email);
    Usuario save(Usuario usuario);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<Usuario> findAll();
}
