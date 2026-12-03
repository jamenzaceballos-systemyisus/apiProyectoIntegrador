package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.InscripcionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.CupoExcedidoException;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionarJugadorServiceTest {

    @Mock
    private JugadorRepositoryPort jugadorRepository;

    @Mock
    private EquipoRepositoryPort equipoRepository;

    @Mock
    private InscripcionRepositoryPort inscripcionRepository;

    @InjectMocks
    private GestionarJugadorService jugadorService;

    @Test
    @DisplayName("Regla 2: Un equipo no puede exceder su cupo_maximo_jugadores")
    void testCrearJugadorExcedeCupoLanzaExcepcion() {
        Long idEquipo = 1L;
        Equipo equipo = Equipo.builder()
                .idEquipo(idEquipo)
                .nombre("Electrónica")
                .cupoMaximoJugadores(5)
                .estado(EstadoEquipo.ACTIVO)
                .build();

        Jugador nuevoJugador = Jugador.builder()
                .idEquipo(idEquipo)
                .cedula("99887766")
                .nombres("Carlos")
                .apellidos("Gómez")
                .build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(jugadorRepository.existsByCedula("99887766")).thenReturn(false);
        // Supongamos que ya hay 5 jugadores activos
        when(jugadorRepository.countByEquipoIdAndEstado(idEquipo, EstadoJugador.ACTIVO)).thenReturn(5L);

        assertThrows(CupoExcedidoException.class, () -> jugadorService.crear(nuevoJugador));

        verify(jugadorRepository, never()).save(any());
    }
}
