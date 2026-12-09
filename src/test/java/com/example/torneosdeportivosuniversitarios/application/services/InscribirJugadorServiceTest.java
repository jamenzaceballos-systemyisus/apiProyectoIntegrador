package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoEventPublisherPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.InscripcionDuplicadaException;
import com.example.torneosdeportivosuniversitarios.domain.exception.TorneoNoDisponibleException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoInscripcion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscribirJugadorServiceTest {

    @Mock
    private InscripcionRepositoryPort inscripcionRepository;

    @Mock
    private JugadorRepositoryPort jugadorRepository;

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @Mock
    private EquipoRepositoryPort equipoRepository;

    @Mock
    private TorneoEventPublisherPort eventPublisher;

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @InjectMocks
    private InscribirJugadorService inscripcionService;

    private Jugador jugador;
    private Torneo torneo;
    private Equipo equipo;

    @BeforeEach
    void setUp() {
        jugador = Jugador.builder()
                .idJugador(1L)
                .idEquipo(10L)
                .cedula("123456789")
                .nombres("Juan")
                .apellidos("Pérez")
                .estado(EstadoJugador.ACTIVO)
                .build();

        equipo = Equipo.builder()
                .idEquipo(10L)
                .nombre("Ingeniería de Sistemas")
                .cupoMaximoJugadores(15)
                .estado(EstadoEquipo.ACTIVO)
                .build();

        torneo = Torneo.builder()
                .idTorneo(100L)
                .nombre("Copa Universitaria")
                .disciplina("Fútbol")
                .estado(EstadoTorneo.EN_CURSO)
                .build();
    }

    @Test
    @DisplayName("Regla 1: Un jugador no puede inscribirse dos veces en el mismo torneo")
    void testInscripcionDuplicadaLanzaExcepcion() {
        when(jugadorRepository.findById(1L)).thenReturn(Optional.of(jugador));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));
        when(inscripcionRepository.existsByJugadorIdAndTorneoId(1L, 100L)).thenReturn(true);

        assertThrows(InscripcionDuplicadaException.class, () ->
                inscripcionService.inscribir(1L, 100L, 10));

        verify(inscripcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Regla 2: Un equipo no puede exceder su cupo máximo de jugadores inscritos")
    void testCupoExcedidoEnInscripcionLanzaExcepcion() {
        when(jugadorRepository.findById(1L)).thenReturn(Optional.of(jugador));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));
        when(inscripcionRepository.existsByJugadorIdAndTorneoId(1L, 100L)).thenReturn(false);
        when(inscripcionRepository.countInscritosByEquipoAndTorneo(10L, 100L)).thenReturn(15L);

        assertThrows(CupoExcedidoException.class, () ->
                inscripcionService.inscribir(1L, 100L, 10));

        verify(inscripcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Regla 6: El dorsal debe ser único dentro del mismo equipo y torneo")
    void testDorsalDuplicadoLanzaExcepcion() {
        when(jugadorRepository.findById(1L)).thenReturn(Optional.of(jugador));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));
        when(inscripcionRepository.existsByJugadorIdAndTorneoId(1L, 100L)).thenReturn(false);
        when(inscripcionRepository.countInscritosByEquipoAndTorneo(10L, 100L)).thenReturn(5L);
        when(inscripcionRepository.existsDorsalInEquipoAndTorneo(10L, 100L, 10)).thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
                inscripcionService.inscribir(1L, 100L, 10));

        verify(inscripcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Inscripción exitosa cuando no hay duplicados y hay cupo")
    void testInscripcionExitosa() {
        when(jugadorRepository.findById(1L)).thenReturn(Optional.of(jugador));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));
        when(inscripcionRepository.existsByJugadorIdAndTorneoId(1L, 100L)).thenReturn(false);
        when(inscripcionRepository.countInscritosByEquipoAndTorneo(10L, 100L)).thenReturn(5L);
        when(inscripcionRepository.existsDorsalInEquipoAndTorneo(10L, 100L, 10)).thenReturn(false);
        when(inscripcionRepository.save(any(InscripcionJugador.class))).thenAnswer(invocation -> {
            InscripcionJugador param = invocation.getArgument(0);
            param.setIdInscripcion(50L);
            return param;
        });

        InscripcionJugador resultado = inscripcionService.inscribir(1L, 100L, 10);

        assertNotNull(resultado);
        assertEquals(50L, resultado.getIdInscripcion());
        assertEquals(EstadoInscripcion.INSCRITO, resultado.getEstado());
        assertEquals(10, resultado.getDorsal());
    }

    @Test
    @DisplayName("No permite inscribir si el torneo ya está finalizado")
    void testTorneoFinalizadoLanzaExcepcion() {
        torneo.setEstado(EstadoTorneo.FINALIZADO);
        when(jugadorRepository.findById(1L)).thenReturn(Optional.of(jugador));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));

        assertThrows(TorneoNoDisponibleException.class, () ->
                inscripcionService.inscribir(1L, 100L, 10));
    }

    @Test
    @DisplayName("Regla 11: un ESTUDIANTE no puede inscribir a un jugador que no es el suyo")
    void testEstudianteNoPuedeInscribirAOtroJugador() {
        Usuario usuario = Usuario.builder().username("est1").idJugador(2L).build();
        when(usuarioRepository.findByUsername("est1")).thenReturn(Optional.of(usuario));

        assertThrows(IllegalStateException.class, () ->
                inscripcionService.inscribirComoUsuario(1L, 100L, 10, "est1"));

        verify(inscripcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Regla 11: un ESTUDIANTE sin jugador vinculado no puede inscribirse")
    void testEstudianteSinJugadorNoPuedeInscribirse() {
        Usuario usuario = Usuario.builder().username("est1").build();
        when(usuarioRepository.findByUsername("est1")).thenReturn(Optional.of(usuario));

        assertThrows(IllegalStateException.class, () ->
                inscripcionService.inscribirComoUsuario(1L, 100L, 10, "est1"));

        verify(inscripcionRepository, never()).save(any());
    }
}
