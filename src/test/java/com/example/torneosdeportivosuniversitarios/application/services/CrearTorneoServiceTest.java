package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrearTorneoServiceTest {

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @InjectMocks
    private CrearTorneoService torneoService;

    @Test
    @DisplayName("Regla 7: El valor de disciplina en Torneo debe validarse contra una lista controlada en código")
    void testDisciplinaInvalidaLanzaExcepcion() {
        Torneo torneo = Torneo.builder()
                .nombre("Torneo de Waterpolo")
                .disciplina("DeporteDesconocido123")
                .fechaInicio(LocalDate.now().plusDays(1))
                .fechaFin(LocalDate.now().plusDays(10))
                .build();

        assertThrows(ReglaNegocioException.class, () -> torneoService.crear(torneo));
        verify(torneoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Disciplina válida permite crear el torneo")
    void testDisciplinaValidaCreaTorneo() {
        Torneo torneo = Torneo.builder()
                .nombre("Torneo Baloncesto")
                .disciplina("Baloncesto")
                .fechaInicio(LocalDate.now().plusDays(1))
                .fechaFin(LocalDate.now().plusDays(10))
                .build();

        when(torneoRepository.save(any(Torneo.class))).thenAnswer(i -> {
            Torneo t = i.getArgument(0);
            t.setIdTorneo(1L);
            return t;
        });

        Torneo creado = torneoService.crear(torneo);

        assertNotNull(creado);
        assertEquals(1L, creado.getIdTorneo());
        assertEquals(EstadoTorneo.PLANIFICADO, creado.getEstado());
        assertNotNull(creado.getFechaCreacion());
    }

    @Test
    @DisplayName("Fecha fin antes de fecha inicio lanza excepción")
    void testFechasInvalidasLanzaExcepcion() {
        Torneo torneo = Torneo.builder()
                .nombre("Torneo Error Fechas")
                .disciplina("Fútbol")
                .fechaInicio(LocalDate.now().plusDays(10))
                .fechaFin(LocalDate.now().plusDays(5))
                .build();

        assertThrows(ReglaNegocioException.class, () -> torneoService.crear(torneo));
        verify(torneoRepository, never()).save(any());
    }
}
