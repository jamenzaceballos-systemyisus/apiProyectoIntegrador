package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.scheduler;

import com.example.torneosdeportivosuniversitarios.application.port.in.EjecutarAutomatizacionUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TorneoCronJobAdapter {

    private final EjecutarAutomatizacionUseCase ejecutarAutomatizacionUseCase;

    public TorneoCronJobAdapter(EjecutarAutomatizacionUseCase ejecutarAutomatizacionUseCase) {
        this.ejecutarAutomatizacionUseCase = ejecutarAutomatizacionUseCase;
    }

    /**
     * Cron Job: Verifica periódicamente si existen torneos PLANIFICADOS que deben pasar a EN_CURSO.
     */
    @Scheduled(cron = "${app.scheduling.torneo-inicio-cron:0 0 * * * ?}")
    public void verificarYIniciarTorneosProgramados() {
        ejecutarAutomatizacionUseCase.ejecutarInicioTorneos();
    }

    /**
     * Cron Job: Verifica periódicamente si existen torneos EN_CURSO cuya fecha_fin ya venció.
     */
    @Scheduled(cron = "${app.scheduling.torneo-cierre-cron:0 30 * * * ?}")
    public void verificarYCerrarTorneosExpirados() {
        ejecutarAutomatizacionUseCase.ejecutarCierreTorneos();
    }

    /**
     * Cron Job: Limpieza periódica preventiva de cachés en memoria.
     */
    @Scheduled(cron = "${app.scheduling.cache-cleanup-cron:0 0 2 * * ?}")
    public void limpiarCachePeriodicamente() {
        ejecutarAutomatizacionUseCase.ejecutarLimpiezaCache();
    }
}
