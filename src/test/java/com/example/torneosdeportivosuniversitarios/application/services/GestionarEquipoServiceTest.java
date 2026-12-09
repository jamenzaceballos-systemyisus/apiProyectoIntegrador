package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.JugadorRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PartidoRepositoryPort;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionarEquipoServiceTest {

    @Mock
    private EquipoRepositoryPort equipoRepository;

    @Mock
    private JugadorRepositoryPort jugadorRepository;

    @Mock
    private PartidoRepositoryPort partidoRepository;

    @InjectMocks
    private GestionarEquipoService equipoService;

    @Test
    @DisplayName("Regla 4: No se puede eliminar un Equipo con partidos ya JUGADO; solo se permite inactivar")
    void testEliminarEquipoConPartidosJugadosSoloInactiva() {
        Long idEquipo = 1L;
        Equipo equipo = Equipo.builder()
                .idEquipo(idEquipo)
                .nombre("Sistemas FC")
                .cupoMaximoJugadores(15)
                .estado(EstadoEquipo.ACTIVO)
                .build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(partidoRepository.existsPlayedMatchesByEquipoId(idEquipo)).thenReturn(true);

        equipoService.eliminarOInactivar(idEquipo);

        // Se verifica que NO se haya llamado a deleteById y sí a save con estado INACTIVO
        verify(equipoRepository, never()).deleteById(idEquipo);
        verify(equipoRepository, times(1)).save(equipo);
        assertEquals(EstadoEquipo.INACTIVO, equipo.getEstado());
    }

    @Test
    @DisplayName("Eliminación física de equipo cuando NO tiene partidos jugados")
    void testEliminarEquipoSinPartidosJugadosEliminaFisico() {
        Long idEquipo = 2L;
        Equipo equipo = Equipo.builder()
                .idEquipo(idEquipo)
                .nombre("Nuevo Equipo")
                .cupoMaximoJugadores(15)
                .estado(EstadoEquipo.ACTIVO)
                .build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(partidoRepository.existsPlayedMatchesByEquipoId(idEquipo)).thenReturn(false);

        equipoService.eliminarOInactivar(idEquipo);

        verify(equipoRepository, times(1)).deleteById(idEquipo);
        verify(equipoRepository, never()).save(equipo);
    }

    @Test
    @DisplayName("Obtener equipo por ID carga correctamente la cantidad de integrantes activos")
    void testObtenerPorIdCargaCantidadIntegrantes() {
        Long idEquipo = 1L;
        Equipo equipo = Equipo.builder()
                .idEquipo(idEquipo)
                .nombre("Sistemas FC")
                .cupoMaximoJugadores(15)
                .estado(EstadoEquipo.ACTIVO)
                .build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(jugadorRepository.countByEquipoIdAndEstado(idEquipo, EstadoJugador.ACTIVO)).thenReturn(7L);

        Equipo resultado = equipoService.obtenerPorId(idEquipo);

        assertEquals(7, resultado.getCantidadIntegrantes());
    }

    @Test
    @DisplayName("Eliminar equipo con jugadores registrados responde error de negocio (no 500)")
    void testEliminarEquipoConJugadoresLanzaReglaNegocio() {
        Long idEquipo = 3L;
        Equipo equipo = Equipo.builder().idEquipo(idEquipo).estado(EstadoEquipo.ACTIVO).build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(partidoRepository.existsPlayedMatchesByEquipoId(idEquipo)).thenReturn(false);
        when(jugadorRepository.findByEquipoId(idEquipo)).thenReturn(List.of(Jugador.builder().idJugador(1L).build()));

        assertThrows(IllegalStateException.class, () -> equipoService.eliminarOInactivar(idEquipo));

        verify(equipoRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Eliminar equipo con partidos programados responde error de negocio (no 500)")
    void testEliminarEquipoConPartidosProgramadosLanzaReglaNegocio() {
        Long idEquipo = 4L;
        Equipo equipo = Equipo.builder().idEquipo(idEquipo).estado(EstadoEquipo.ACTIVO).build();

        when(equipoRepository.findById(idEquipo)).thenReturn(Optional.of(equipo));
        when(partidoRepository.existsPlayedMatchesByEquipoId(idEquipo)).thenReturn(false);
        when(jugadorRepository.findByEquipoId(idEquipo)).thenReturn(List.of());
        when(partidoRepository.existsMatchesByEquipoId(idEquipo)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> equipoService.eliminarOInactivar(idEquipo));

        verify(equipoRepository, never()).deleteById(any());
    }
}
