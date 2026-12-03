package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.scheduler;

import com.example.torneosdeportivosuniversitarios.application.port.in.EjecutarAutomatizacionUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TorneoCronJobAdapterTest {

    @Mock
    private EjecutarAutomatizacionUseCase ejecutarAutomatizacionUseCase;

    @InjectMocks
    private TorneoCronJobAdapter cronJobAdapter;

    @Test
    @DisplayName("Cron Job: Delega el inicio automático de torneos al caso de uso de automatización")
    void testCronIniciaTorneoPlanificadoPorFecha() {
        cronJobAdapter.verificarYIniciarTorneosProgramados();
        verify(ejecutarAutomatizacionUseCase, times(1)).ejecutarInicioTorneos();
    }

    @Test
    @DisplayName("Cron Job: Delega el cierre automático de torneos expirados al caso de uso de automatización")
    void testCronCierraTorneoExpiradoPorFecha() {
        cronJobAdapter.verificarYCerrarTorneosExpirados();
        verify(ejecutarAutomatizacionUseCase, times(1)).ejecutarCierreTorneos();
    }

    @Test
    @DisplayName("Cron Job: Delega la limpieza preventiva de caché al caso de uso de automatización")
    void testCronLimpiezaCacheSinErrores() {
        cronJobAdapter.limpiarCachePeriodicamente();
        verify(ejecutarAutomatizacionUseCase, times(1)).ejecutarLimpiezaCache();
    }
}
