package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.RegistrarUsuarioUseCase;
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

import java.time.LocalDateTime;

@Service
@Transactional
public class RegistrarUsuarioService implements RegistrarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final RolRepositoryPort rolRepository;
    private final JugadorRepositoryPort jugadorRepository;
    private final PasswordEncoderPort passwordEncoder;

    public RegistrarUsuarioService(UsuarioRepositoryPort usuarioRepository,
                                   RolRepositoryPort rolRepository,
                                   JugadorRepositoryPort jugadorRepository,
                                   PasswordEncoderPort passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.jugadorRepository = jugadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Usuario registrar(Usuario usuario, Long idRol, Long idJugador) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new ReglaNegocioException("El username '" + usuario.getUsername() + "' ya se encuentra en uso.");
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ReglaNegocioException("El email '" + usuario.getEmail() + "' ya se encuentra registrado.");
        }

        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("El rol con id " + idRol + " no existe."));

        if (idJugador != null) {
            boolean existeJugador = jugadorRepository.existsById(idJugador);
            if (!existeJugador) {
                throw new RecursoNoEncontradoException("El jugador con id " + idJugador + " no existe.");
            }
        }

        usuario.setRol(rol);
        usuario.setIdJugador(idJugador);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuario.setFechaCreacion(LocalDateTime.now());

        return usuarioRepository.save(usuario);
    }
}
