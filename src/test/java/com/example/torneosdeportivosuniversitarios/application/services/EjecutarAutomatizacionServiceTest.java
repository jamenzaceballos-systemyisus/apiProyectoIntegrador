package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.out.CacheManagementPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.ResultadoAutomatizacion;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EjecutarAutomatizacionServiceTest {

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @Mock
    private CacheManagementPort cacheManagementPort;

    @InjectMocks
    private EjecutarAutomatizacionService automatizacionService;

    @Test
    @DisplayName("Automatización: Inicia torneos PLANIFICADO cuya fechaInicio llegó hoy y limpia caché")
    void testEjecutarInicioTorneos() {
        LocalDate hoy = LocalDate.now();
        Torneo torneo = Torneo.builder()
                .idTorneo(1L)
                .nombre("Copa Universitaria")
                .estado(EstadoTorneo.PLANIFICADO)
                .fechaInicio(hoy)
                .fechaFin(hoy.plusDays(15))
                .build();

        when(torneoRepository.findAll(null, EstadoTorneo.PLANIFICADO)).thenReturn(List.of(torneo));

        ResultadoAutomatizacion resultado = automatizacionService.ejecutarInicioTorneos();

        assertEquals(EstadoTorneo.EN_CURSO, torneo.getEstado());
        assertEquals(1, resultado.getRegistrosAfectados());
        verify(torneoRepository, times(1)).save(torneo);
        verify(cacheManagementPort, times(1)).limpiarCaches(anyList());
    }

    @Test
    @DisplayName("Automatización: Finaliza torneos EN_CURSO cuya fechaFin ya venció y limpia caché")
    void testEjecutarCierreTorneos() {
        LocalDate ayer = LocalDate.now().minusDays(1);
        Torneo torneo = Torneo.builder()
                .idTorneo(2L)
                .nombre("Copa Cerrada")
                .estado(EstadoTorneo.EN_CURSO)
                .fechaInicio(ayer.minusDays(20))
                .fechaFin(ayer)
                .build();

        when(torneoRepository.findAll(null, EstadoTorneo.EN_CURSO)).thenReturn(List.of(torneo));

        ResultadoAutomatizacion resultado = automatizacionService.ejecutarCierreTorneos();

        assertEquals(EstadoTorneo.FINALIZADO, torneo.getEstado());
        assertEquals(1, resultado.getRegistrosAfectados());
        verify(torneoRepository, times(1)).save(torneo);
        verify(cacheManagementPort, times(1)).limpiarCaches(anyList());
    }

    @Test
    @DisplayName("Automatización: Limpia todas las cachés registradas")
    void testEjecutarLimpiezaCache() {
        when(cacheManagementPort.obtenerNombresCache()).thenReturn(List.of("torneos", "tablaPosiciones", "roles"));

        ResultadoAutomatizacion resultado = automatizacionService.ejecutarLimpiezaCache();

        assertEquals(3, resultado.getRegistrosAfectados());
        verify(cacheManagementPort, times(1)).limpiarCaches(List.of("torneos", "tablaPosiciones", "roles"));
    }
}
