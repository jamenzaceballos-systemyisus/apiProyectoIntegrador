package com.uniajc.torneos.infrastructure.adapter.out.persistence;

import com.uniajc.torneos.application.port.out.UsuarioRepositoryPort;
import com.uniajc.torneos.domain.model.Usuario;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.UsuarioEntity;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa.UsuarioJpaRepository;
import com.uniajc.torneos.infrastructure.adapter.out.persistence.mapper.UsuarioPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository usuarioJpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository usuarioJpaRepository) {
        this.usuarioJpaRepository = usuarioJpaRepository;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return usuarioJpaRepository.findById(id).map(UsuarioPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return usuarioJpaRepository.findByUsername(username).map(UsuarioPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        return usuarioJpaRepository.findByEmail(email).map(UsuarioPersistenceMapper::toDomain);
    }

    @Override
    public Usuario save(Usuario usuario) {
        UsuarioEntity entity = UsuarioPersistenceMapper.toEntity(usuario);
        UsuarioEntity saved = usuarioJpaRepository.save(entity);
        return UsuarioPersistenceMapper.toDomain(saved);
    }

    @Override
    public boolean existsByUsername(String username) {
        return usuarioJpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return usuarioJpaRepository.existsByEmail(email);
    }

    @Override
    public List<Usuario> findAll() {
        return usuarioJpaRepository.findAll().stream()
                .map(UsuarioPersistenceMapper::toDomain)
                .toList();
    }
}
