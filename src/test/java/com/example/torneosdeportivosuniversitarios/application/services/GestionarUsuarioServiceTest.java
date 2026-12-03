package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PasswordEncoderPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionarUsuarioServiceTest {

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private RolRepositoryPort rolRepository;

    @Mock
    private JugadorRepositoryPort jugadorRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @InjectMocks
    private GestionarUsuarioService gestionarUsuarioService;

    @Test
    @DisplayName("Usuarios: Permite cambiar estado de ACTIVO a BLOQUEADO")
    void testCambiarEstadoUsuario() {
        Usuario usuario = Usuario.builder()
                .idUsuario(2L)
                .username("estudiante1")
                .estado(EstadoUsuario.ACTIVO)
                .build();

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario actualizado = gestionarUsuarioService.cambiarEstado(2L, EstadoUsuario.BLOQUEADO);

        assertEquals(EstadoUsuario.BLOQUEADO, actualizado.getEstado());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Usuarios: Permite cambiar el rol de un usuario existente")
    void testCambiarRolUsuario() {
        Usuario usuario = Usuario.builder().idUsuario(2L).username("arbitro1").build();
        Rol nuevoRol = Rol.builder().idRol(2L).nombre("ROLE_ARBITRO").build();

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(rolRepository.findById(2L)).thenReturn(Optional.of(nuevoRol));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario actualizado = gestionarUsuarioService.cambiarRol(2L, 2L);

        assertEquals("ROLE_ARBITRO", actualizado.getRol().getNombre());
    }

    @Test
    @DisplayName("Usuarios: No permite eliminar al administrador principal")
    void testNoPermiteEliminarAdminPrincipal() {
        Usuario admin = Usuario.builder().idUsuario(1L).username("admin").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(ReglaNegocioException.class, () -> gestionarUsuarioService.eliminar(1L));
        verify(usuarioRepository, never()).deleteById(any());
    }
}
