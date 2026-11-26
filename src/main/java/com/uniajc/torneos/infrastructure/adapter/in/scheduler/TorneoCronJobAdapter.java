package com.uniajc.torneos.infrastructure.adapter.in.scheduler;

import com.uniajc.torneos.application.port.out.TorneoRepositoryPort;
import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class TorneoCronJobAdapter {

    private static final Logger log = LoggerFactory.getLogger(TorneoCronJobAdapter.class);

    private final TorneoRepositoryPort torneoRepository;

    public TorneoCronJobAdapter(TorneoRepositoryPort torneoRepository) {
        this.torneoRepository = torneoRepository;
    }

    /**
     * Cron Job: Se ejecuta periódicamente (por defecto cada hora en el minuto 0)
     * para verificar si existen torneos PLANIFICADOS que deben pasar a EN_CURSO
     * debido a que su fecha_inicio ya llegó o venció.
     */
    @Scheduled(cron = "${app.scheduling.torneo-inicio-cron:0 0 * * * ?}")
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public void verificarYIniciarTorneosProgramados() {
        log.info("[CRON-JOB] Iniciando verificación automática de torneos para inicio...");
        LocalDate hoy = LocalDate.now();

        List<Torneo> planificados = torneoRepository.findAll(null, EstadoTorneo.PLANIFICADO);
        int iniciados = 0;

        for (Torneo torneo : planificados) {
            if (torneo.getFechaInicio() != null &&
                    (!torneo.getFechaInicio().isAfter(hoy))) { // fechaInicio <= hoy
                torneo.setEstado(EstadoTorneo.EN_CURSO);
                torneoRepository.save(torneo);
                iniciados++;
                log.info("[CRON-JOB] Torneo ID {} ('{}') ha cambiado automáticamente a EN_CURSO.",
                        torneo.getIdTorneo(), torneo.getNombre());
            }
        }

        log.info("[CRON-JOB] Verificación de inicio completada. Torneos iniciados: {}", iniciados);
    }

    /**
     * Cron Job: Se ejecuta periódicamente para verificar si existen torneos EN_CURSO
     * cuya fecha_fin ya ha pasado y deben finalizarse automáticamente.
     */
    @Scheduled(cron = "${app.scheduling.torneo-cierre-cron:0 30 * * * ?}")
    @CacheEvict(value = {"torneos", "tablaPosiciones"}, allEntries = true)
    public void verificarYCerrarTorneosExpirados() {
        log.info("[CRON-JOB] Iniciando verificación automática de torneos para cierre...");
        LocalDate hoy = LocalDate.now();

        List<Torneo> enCurso = torneoRepository.findAll(null, EstadoTorneo.EN_CURSO);
        int cerrados = 0;

        for (Torneo torneo : enCurso) {
            if (torneo.getFechaFin() != null && torneo.getFechaFin().isBefore(hoy)) { // fechaFin < hoy
                torneo.setEstado(EstadoTorneo.FINALIZADO);
                torneoRepository.save(torneo);
                cerrados++;
                log.info("[CRON-JOB] Torneo ID {} ('{}') ha finalizado automáticamente por fecha cumplida.",
                        torneo.getIdTorneo(), torneo.getNombre());
            }
        }

        log.info("[CRON-JOB] Verificación de cierre completada. Torneos finalizados: {}", cerrados);
    }

    /**
     * Cron Job: Limpieza periódica preventiva de cachés en memoria
     * (por defecto se ejecuta cada día a las 02:00 AM).
     */
    @Scheduled(cron = "${app.scheduling.cache-cleanup-cron:0 0 2 * * ?}")
    @CacheEvict(value = {"tablaPosiciones", "torneos", "roles"}, allEntries = true)
    public void limpiarCachePeriodicamente() {
        log.info("[CRON-JOB] Mantenimiento preventivo: Cachés de torneos y tabla de posiciones depuradas exitosamente.");
    }
}
