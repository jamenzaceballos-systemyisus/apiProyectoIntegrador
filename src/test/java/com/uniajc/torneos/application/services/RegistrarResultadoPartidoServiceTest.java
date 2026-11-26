package com.uniajc.torneos.application.services;

import com.uniajc.torneos.application.port.out.EquipoRepositoryPort;
import com.uniajc.torneos.application.port.out.PartidoRepositoryPort;
import com.uniajc.torneos.application.port.out.TorneoEventPublisherPort;
import com.uniajc.torneos.application.port.out.TorneoRepositoryPort;
import com.uniajc.torneos.application.port.out.UsuarioRepositoryPort;
import com.uniajc.torneos.domain.exception.TorneoNoDisponibleException;
import com.uniajc.torneos.domain.model.Partido;
import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoPartido;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrarResultadoPartidoServiceTest {

    @Mock
    private PartidoRepositoryPort partidoRepository;

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @Mock
    private EquipoRepositoryPort equipoRepository;

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private TorneoEventPublisherPort eventPublisher;

    @InjectMocks
    private RegistrarResultadoPartidoService partidoService;

    private Partido partido;
    private Torneo torneo;

    @BeforeEach
    void setUp() {
        partido = Partido.builder()
                .idPartido(5L)
                .idTorneo(100L)
                .idEquipoLocal(1L)
                .idEquipoVisitante(2L)
                .fechaPartido(LocalDateTime.now())
                .estado(EstadoPartido.PROGRAMADO)
                .build();

        torneo = Torneo.builder()
                .idTorneo(100L)
                .nombre("Torneo Interfacultades")
                .disciplina("Fútbol")
                .estado(EstadoTorneo.EN_CURSO)
                .build();
    }

    @Test
    @DisplayName("Regla 3: No se puede registrar resultado de un Partido si el Torneo no está en estado EN_CURSO")
    void testRegistrarResultadoTorneoPlanificadoLanzaExcepcion() {
        torneo.setEstado(EstadoTorneo.PLANIFICADO);
        when(partidoRepository.findById(5L)).thenReturn(Optional.of(partido));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));

        assertThrows(TorneoNoDisponibleException.class, () ->
                partidoService.registrarResultado(5L, 2, 1));

        verify(partidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registro exitoso de resultado cuando el Torneo está EN_CURSO")
    void testRegistrarResultadoTorneoEnCursoExitoso() {
        when(partidoRepository.findById(5L)).thenReturn(Optional.of(partido));
        when(torneoRepository.findById(100L)).thenReturn(Optional.of(torneo));
        when(partidoRepository.save(any(Partido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Partido resultado = partidoService.registrarResultado(5L, 3, 1);

        assertNotNull(resultado);
        assertEquals(EstadoPartido.JUGADO, resultado.getEstado());
        assertEquals(3, resultado.getMarcadorLocal());
        assertEquals(1, resultado.getMarcadorVisitante());
    }
}
