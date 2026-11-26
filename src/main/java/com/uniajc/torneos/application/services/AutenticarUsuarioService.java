package com.uniajc.torneos.application.services;

import com.uniajc.torneos.application.port.in.AutenticarUsuarioUseCase;
import com.uniajc.torneos.application.port.out.PasswordEncoderPort;
import com.uniajc.torneos.application.port.out.TokenProviderPort;
import com.uniajc.torneos.application.port.out.UsuarioRepositoryPort;
import com.uniajc.torneos.domain.exception.RecursoNoEncontradoException;
import com.uniajc.torneos.domain.exception.ReglaNegocioException;
import com.uniajc.torneos.domain.model.Usuario;
import com.uniajc.torneos.domain.model.enums.EstadoUsuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AutenticarUsuarioService implements AutenticarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    public AutenticarUsuarioService(UsuarioRepositoryPort usuarioRepository,
                                    PasswordEncoderPort passwordEncoder,
                                    TokenProviderPort tokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public String autenticar(String username, String password) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ReglaNegocioException("Credenciales incorrectas."));

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new ReglaNegocioException("La cuenta de usuario se encuentra bloqueada o inactiva.");
        }

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new ReglaNegocioException("Credenciales incorrectas.");
        }

        return tokenProvider.generarToken(usuario);
    }

    @Override
    public Usuario obtenerUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));
    }
}
