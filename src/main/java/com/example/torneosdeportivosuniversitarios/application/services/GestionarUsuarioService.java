package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarUsuarioUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PasswordEncoderPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GestionarUsuarioService implements GestionarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final RolRepositoryPort rolRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final PasswordEncoderPort passwordEncoder;

    public GestionarUsuarioService(UsuarioRepositoryPort usuarioRepository,
                                   RolRepositoryPort rolRepository,
                                   JugadorRepositoryPort jugadorRepository,
                                   PasswordEncoderPort passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.jugadorRepository = jugadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + id + " no encontrado."));
    }

    @Override
    public Usuario actualizar(Long id, String email, String password, Long idRol, Long idJugador) {
        Usuario existente = obtenerPorId(id);

        if (email != null && !email.isBlank() && !email.equalsIgnoreCase(existente.getEmail())) {
            if (usuarioRepository.existsByEmail(email)) {
                throw new ReglaNegocioException("El email '" + email + "' ya está registrado por otro usuario.");
            }
            existente.setEmail(email);
        }

        if (password != null && !password.isBlank()) {
            existente.setPassword(passwordEncoder.encode(password));
        }

        if (idRol != null) {
            Rol rol = rolRepository.findById(idRol)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol con id " + idRol + " no encontrado."));
            existente.setRol(rol);
        }

        if (idJugador != null) {
            if (!jugadorRepository.existsById(idJugador)) {
                throw new RecursoNoEncontradoException("Jugador con id " + idJugador + " no encontrado.");
            }
            existente.setIdJugador(idJugador);
        }

        return usuarioRepository.save(existente);
    }

    @Override
    public Usuario cambiarEstado(Long id, EstadoUsuario estado) {
        if (estado == null) {
            throw new ReglaNegocioException("El estado del usuario es obligatorio.");
        }
        Usuario existente = obtenerPorId(id);
        existente.setEstado(estado);
        return usuarioRepository.save(existente);
    }

    @Override
    public Usuario cambiarRol(Long id, Long idRol) {
        Usuario existente = obtenerPorId(id);
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol con id " + idRol + " no encontrado."));
        existente.setRol(rol);
        return usuarioRepository.save(existente);
    }

    @Override
    public void eliminar(Long id) {
        Usuario existente = obtenerPorId(id);
        if ("admin".equalsIgnoreCase(existente.getUsername())) {
            throw new ReglaNegocioException("No se permite eliminar el usuario administrador principal.");
        }
        usuarioRepository.deleteById(id);
    }
}
