package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.EquipoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.PartidoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.domain.model.TablaPosicionesItem;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarTablaPosicionesServiceTest {

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @Mock
    private PartidoRepositoryPort partidoRepository;

    @Mock
    private EquipoRepositoryPort equipoRepository;

    @InjectMocks
    private ConsultarTablaPosicionesService tablaService;

    @Test
    @DisplayName("Regla 5: La tabla de posiciones se calcula dinámicamente a partir de partidos JUGADO (victoria=3, empate=1, derrota=0)")
    void testCalculoTablaPosicionesDinamica() {
        Long idTorneo = 1L;

        when(torneoRepository.existsById(idTorneo)).thenReturn(true);

        when(equipoRepository.findById(1L)).thenReturn(Optional.of(Equipo.builder().idEquipo(1L).nombre("Ingeniería").build()));
        when(equipoRepository.findById(2L)).thenReturn(Optional.of(Equipo.builder().idEquipo(2L).nombre("Medicina").build()));
        when(equipoRepository.findById(3L)).thenReturn(Optional.of(Equipo.builder().idEquipo(3L).nombre("Derecho").build()));

        // Partido 1: Ingeniería (1) 2 - 1 Medicina (2) -> Ing gana 3pts, Med 0pts
        Partido p1 = Partido.builder()
                .idPartido(10L)
                .idTorneo(idTorneo)
                .idEquipoLocal(1L)
                .idEquipoVisitante(2L)
                .marcadorLocal(2)
                .marcadorVisitante(1)
                .estado(EstadoPartido.JUGADO)
                .build();

        // Partido 2: Medicina (2) 1 - 1 Derecho (3) -> Med 1pt, Der 1pt
        Partido p2 = Partido.builder()
                .idPartido(11L)
                .idTorneo(idTorneo)
                .idEquipoLocal(2L)
                .idEquipoVisitante(3L)
                .marcadorLocal(1)
                .marcadorVisitante(1)
                .estado(EstadoPartido.JUGADO)
                .build();

        when(partidoRepository.findByTorneoIdAndEstado(idTorneo, EstadoPartido.JUGADO))
                .thenReturn(List.of(p1, p2));

        List<TablaPosicionesItem> tabla = tablaService.consultar(idTorneo);

        assertEquals(3, tabla.size());

        // 1er lugar: Ingeniería (3 pts, 1 PJ, 1 PG, GF=2, GC=1, Dif=+1)
        TablaPosicionesItem primero = tabla.get(0);
        assertEquals("Ingeniería", primero.getNombreEquipo());
        assertEquals(3, primero.getPuntos());
        assertEquals(1, primero.getPartidosJugados());
        assertEquals(1, primero.getPartidosGanados());
        assertEquals(1, primero.getDiferenciaGoles());

        // 2do y 3er lugar tienen 1 punto cada uno.
        // Medicina tiene Dif = -1 (GF=2, GC=3)
        // Derecho tiene Dif = 0 (GF=1, GC=1) -> Derecho debe estar segundo por mejor diferencia de goles!
        TablaPosicionesItem segundo = tabla.get(1);
        assertEquals("Derecho", segundo.getNombreEquipo());
        assertEquals(1, segundo.getPuntos());
        assertEquals(0, segundo.getDiferenciaGoles());

        TablaPosicionesItem tercero = tabla.get(2);
        assertEquals("Medicina", tercero.getNombreEquipo());
        assertEquals(1, tercero.getPuntos());
        assertEquals(-1, tercero.getDiferenciaGoles());
    }
}
