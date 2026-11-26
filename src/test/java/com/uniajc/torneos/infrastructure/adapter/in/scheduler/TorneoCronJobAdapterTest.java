package com.uniajc.torneos.infrastructure.adapter.in.scheduler;

import com.uniajc.torneos.application.port.out.TorneoRepositoryPort;
import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TorneoCronJobAdapterTest {

    @Mock
    private TorneoRepositoryPort torneoRepository;

    @InjectMocks
    private TorneoCronJobAdapter cronJobAdapter;

    @Test
    @DisplayName("Cron Job: Torneo planificado con fecha de inicio hoy debe pasar automáticamente a EN_CURSO")
    void testCronIniciaTorneoPlanificadoPorFecha() {
        LocalDate hoy = LocalDate.now();
        Torneo torneo = Torneo.builder()
                .idTorneo(1L)
                .nombre("Copa Universitaria")
                .estado(EstadoTorneo.PLANIFICADO)
                .fechaInicio(hoy)
                .fechaFin(hoy.plusDays(30))
                .build();

        when(torneoRepository.findAll(null, EstadoTorneo.PLANIFICADO))
                .thenReturn(List.of(torneo));

        cronJobAdapter.verificarYIniciarTorneosProgramados();

        assertEquals(EstadoTorneo.EN_CURSO, torneo.getEstado());
        verify(torneoRepository, times(1)).save(torneo);
    }

    @Test
    @DisplayName("Cron Job: Torneo EN_CURSO con fecha fin anterior a hoy debe finalizarse automáticamente")
    void testCronCierraTorneoExpiradoPorFecha() {
        LocalDate ayer = LocalDate.now().minusDays(1);
        Torneo torneo = Torneo.builder()
                .idTorneo(2L)
                .nombre("Torneo Finalizado")
                .estado(EstadoTorneo.EN_CURSO)
                .fechaInicio(ayer.minusDays(30))
                .fechaFin(ayer)
                .build();

        when(torneoRepository.findAll(null, EstadoTorneo.EN_CURSO))
                .thenReturn(List.of(torneo));

        cronJobAdapter.verificarYCerrarTorneosExpirados();

        assertEquals(EstadoTorneo.FINALIZADO, torneo.getEstado());
        verify(torneoRepository, times(1)).save(torneo);
    }

    @Test
    @DisplayName("Cron Job: Limpieza de caché no lanza excepciones")
    void testCronLimpiezaCacheSinErrores() {
        cronJobAdapter.limpiarCachePeriodicamente();
        // Verifica que la invocación concluya satisfactoriamente
    }
}
