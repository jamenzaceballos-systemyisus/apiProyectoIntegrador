package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.RegistrarUsuarioUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PasswordEncoderPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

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
    public Usuario registrar(Usuario usuario, Long idRol, Long idJugador, boolean solicitanteEsAdmin) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalStateException("El username '" + usuario.getUsername() + "' ya se encuentra en uso.");
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalStateException("El email '" + usuario.getEmail() + "' ya se encuentra registrado.");
        }

        Rol rol = resolverRol(idRol, solicitanteEsAdmin);

        if (idJugador != null) {
            if (!solicitanteEsAdmin) {
                throw new IllegalStateException(
                        "Solo un administrador puede vincular un jugador existente al registrar un usuario.");
            }
            if (!jugadorRepository.existsById(idJugador)) {
                throw new NoSuchElementException("El jugador con id " + idJugador + " no existe.");
            }
            if (usuarioRepository.existsByIdJugador(idJugador)) {
                throw new IllegalStateException("El jugador con id " + idJugador + " ya está vinculado a otro usuario.");
            }
        }

        usuario.setRol(rol);
        usuario.setIdJugador(idJugador);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuario.setFechaCreacion(LocalDateTime.now());

        return usuarioRepository.save(usuario);
    }

    private Rol resolverRol(Long idRol, boolean solicitanteEsAdmin) {
        Rol rolPorDefecto = rolRepository.findByNombre(ROL_POR_DEFECTO)
                .orElseThrow(() -> new NoSuchElementException("El rol " + ROL_POR_DEFECTO + " no existe."));

        if (idRol == null || idRol.equals(rolPorDefecto.getIdRol())) {
            return rolPorDefecto;
        }

        if (!solicitanteEsAdmin) {
            throw new IllegalStateException(
                    "Solo un administrador puede registrar usuarios con un rol distinto a " + ROL_POR_DEFECTO + ".");
        }

        return rolRepository.findById(idRol)
                .orElseThrow(() -> new NoSuchElementException("El rol con id " + idRol + " no existe."));
    }
}
