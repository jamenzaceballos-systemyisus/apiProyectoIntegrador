package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PasswordEncoderPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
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
class RegistrarUsuarioServiceTest {

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private RolRepositoryPort rolRepository;

    @Mock
    private JugadorRepositoryPort jugadorRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @InjectMocks
    private RegistrarUsuarioService registrarUsuarioService;

    private final Rol rolEstudiante = Rol.builder().idRol(3L).nombre("ROLE_ESTUDIANTE").build();
    private final Rol rolAdmin = Rol.builder().idRol(1L).nombre("ROLE_ADMIN").build();

    private Usuario nuevoUsuario;

    @BeforeEach
    void setUp() {
        nuevoUsuario = Usuario.builder()
                .username("estudiante1")
                .email("estudiante1@uniajc.edu.co")
                .password("secreto123")
                .build();
        when(rolRepository.findByNombre("ROLE_ESTUDIANTE")).thenReturn(Optional.of(rolEstudiante));
    }

    @Test
    @DisplayName("Registro público sin rol: el usuario queda como ROLE_ESTUDIANTE")
    void testRegistroPublicoAsignaRolEstudiante() {
        when(passwordEncoder.encode("secreto123")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario registrado = registrarUsuarioService.registrar(nuevoUsuario, null, null, false);

        assertEquals("ROLE_ESTUDIANTE", registrado.getRol().getNombre());
        assertEquals("hash", registrado.getPassword());
    }

    @Test
    @DisplayName("Seguridad: un usuario no admin no puede registrarse con ROLE_ADMIN")
    void testRegistroPublicoConRolAdminEsRechazado() {
        assertThrows(IllegalStateException.class,
                () -> registrarUsuarioService.registrar(nuevoUsuario, rolAdmin.getIdRol(), null, false));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Seguridad: un usuario no admin no puede vincularse a un jugador existente")
    void testRegistroPublicoConJugadorEsRechazado() {
        assertThrows(IllegalStateException.class,
                () -> registrarUsuarioService.registrar(nuevoUsuario, null, 5L, false));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un ADMIN autenticado sí puede registrar usuarios con otro rol")
    void testAdminPuedeAsignarRol() {
        when(rolRepository.findById(1L)).thenReturn(Optional.of(rolAdmin));
        when(passwordEncoder.encode("secreto123")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario registrado = registrarUsuarioService.registrar(nuevoUsuario, 1L, null, true);

        assertEquals("ROLE_ADMIN", registrado.getRol().getNombre());
    }
}
