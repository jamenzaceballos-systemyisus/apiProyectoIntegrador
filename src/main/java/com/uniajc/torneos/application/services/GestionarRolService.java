package com.uniajc.torneos.application.services;

import com.uniajc.torneos.application.port.in.GestionarRolUseCase;
import com.uniajc.torneos.application.port.out.RolRepositoryPort;
import com.uniajc.torneos.domain.exception.RecursoNoEncontradoException;
import com.uniajc.torneos.domain.exception.ReglaNegocioException;
import com.uniajc.torneos.domain.model.Rol;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GestionarRolService implements GestionarRolUseCase {

    private final RolRepositoryPort rolRepository;

    public GestionarRolService(RolRepositoryPort rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    @CacheEvict(value = "roles", allEntries = true)
    public Rol crear(Rol rol) {
        if (rolRepository.findByNombre(rol.getNombre()).isPresent()) {
            throw new ReglaNegocioException("El rol '" + rol.getNombre() + "' ya existe.");
        }
        return rolRepository.save(rol);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "roles")
    public List<Rol> listar() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "roles", key = "#id")
    public Rol obtenerPorId(Long id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol con id " + id + " no encontrado."));
    }

    @Override
    @CacheEvict(value = "roles", allEntries = true)
    public Rol actualizar(Long id, Rol rolActualizado) {
        Rol rolExistente = obtenerPorId(id);
        rolExistente.setNombre(rolActualizado.getNombre());
        rolExistente.setDescripcion(rolActualizado.getDescripcion());
        return rolRepository.save(rolExistente);
    }

    @Override
    @CacheEvict(value = "roles", allEntries = true)
    public void eliminar(Long id) {
        if (!rolRepository.findById(id).isPresent()) {
            throw new RecursoNoEncontradoException("Rol con id " + id + " no encontrado.");
        }
        rolRepository.deleteById(id);
    }
}
