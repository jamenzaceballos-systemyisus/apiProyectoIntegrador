package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.EjecutarAutomatizacionUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.CacheManagementPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.TorneoRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.ResultadoAutomatizacion;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import com.example.torneosdeportivosuniversitarios.domain.service.TorneoEstadoDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EjecutarAutomatizacionService implements EjecutarAutomatizacionUseCase {

    private static final Logger log = LoggerFactory.getLogger(EjecutarAutomatizacionService.class);

    public static final String TAREA_INICIO_TORNEOS = "INICIO_AUTOMATICO_TORNEOS";
    public static final String TAREA_CIERRE_TORNEOS = "CIERRE_AUTOMATICO_TORNEOS";
    public static final String TAREA_LIMPIEZA_CACHE = "LIMPIEZA_CACHE";

    private static final List<String> CACHES_TORNEOS = List.of("torneos", "tablaPosiciones");
    private static final List<String> TODAS_LAS_CACHES = List.of("tablaPosiciones", "torneos", "roles");

    private final TorneoRepositoryPort torneoRepository;
    private final CacheManagementPort cacheManagementPort;
    private final TorneoEstadoDomainService torneoEstadoDomainService;
    private final Map<String, ResultadoAutomatizacion> ultimasEjecuciones = new ConcurrentHashMap<>();

    public EjecutarAutomatizacionService(TorneoRepositoryPort torneoRepository,
                                         CacheManagementPort cacheManagementPort) {
        this.torneoRepository = torneoRepository;
        this.cacheManagementPort = cacheManagementPort;
        this.torneoEstadoDomainService = new TorneoEstadoDomainService();
    }

    @Override
    @Transactional
    public ResultadoAutomatizacion ejecutarInicioTorneos() {
        log.info("[AUTOMATIZACION] Iniciando verificación automática de torneos para inicio...");
        LocalDate hoy = LocalDate.now();
        List<Torneo> planificados = torneoRepository.findAll(null, EstadoTorneo.PLANIFICADO);
        int iniciados = 0;

        for (Torneo torneo : planificados) {
            if (torneoEstadoDomainService.debeIniciarAutomaticamente(torneo, hoy)) {
                torneo.setEstado(EstadoTorneo.EN_CURSO);
                torneoRepository.save(torneo);
                iniciados++;
                log.info("[AUTOMATIZACION] Torneo ID {} ('{}') cambió automáticamente a EN_CURSO.",
                        torneo.getIdTorneo(), torneo.getNombre());
            }
        }

        if (iniciados > 0) {
            cacheManagementPort.limpiarCaches(CACHES_TORNEOS);
        }

        ResultadoAutomatizacion resultado = ResultadoAutomatizacion.builder()
                .tarea(TAREA_INICIO_TORNEOS)
                .registrosAfectados(iniciados)
                .estado("COMPLETADO")
                .mensaje("Verificación de inicio completada. Torneos iniciados: " + iniciados)
                .fechaEjecucion(LocalDateTime.now())
                .build();

        ultimasEjecuciones.put(TAREA_INICIO_TORNEOS, resultado);
        return resultado;
    }

    @Override
    @Transactional
    public ResultadoAutomatizacion ejecutarCierreTorneos() {
        log.info("[AUTOMATIZACION] Iniciando verificación automática de torneos para cierre...");
        LocalDate hoy = LocalDate.now();
        List<Torneo> enCurso = torneoRepository.findAll(null, EstadoTorneo.EN_CURSO);
        int cerrados = 0;

        for (Torneo torneo : enCurso) {
            if (torneoEstadoDomainService.debeFinalizarAutomaticamente(torneo, hoy)) {
                torneo.setEstado(EstadoTorneo.FINALIZADO);
                torneoRepository.save(torneo);
                cerrados++;
                log.info("[AUTOMATIZACION] Torneo ID {} ('{}') finalizó automáticamente por fecha cumplida.",
                        torneo.getIdTorneo(), torneo.getNombre());
            }
        }

        if (cerrados > 0) {
            cacheManagementPort.limpiarCaches(CACHES_TORNEOS);
        }

        ResultadoAutomatizacion resultado = ResultadoAutomatizacion.builder()
                .tarea(TAREA_CIERRE_TORNEOS)
                .registrosAfectados(cerrados)
                .estado("COMPLETADO")
                .mensaje("Verificación de cierre completada. Torneos finalizados: " + cerrados)
                .fechaEjecucion(LocalDateTime.now())
                .build();

        ultimasEjecuciones.put(TAREA_CIERRE_TORNEOS, resultado);
        return resultado;
    }

    @Override
    public ResultadoAutomatizacion ejecutarLimpiezaCache() {
        List<String> caches = cacheManagementPort.obtenerNombresCache();
        List<String> objetivo = (caches != null && !caches.isEmpty()) ? caches : TODAS_LAS_CACHES;
        cacheManagementPort.limpiarCaches(objetivo);

        log.info("[AUTOMATIZACION] Mantenimiento preventivo: Cachés {} depuradas exitosamente.", objetivo);

        ResultadoAutomatizacion resultado = ResultadoAutomatizacion.builder()
                .tarea(TAREA_LIMPIEZA_CACHE)
                .registrosAfectados(objetivo.size())
                .estado("COMPLETADO")
                .mensaje("Cachés depuradas exitosamente: " + String.join(", ", objetivo))
                .fechaEjecucion(LocalDateTime.now())
                .build();

        ultimasEjecuciones.put(TAREA_LIMPIEZA_CACHE, resultado);
        return resultado;
    }

    @Override
    @Transactional
    public List<ResultadoAutomatizacion> ejecutarTodas() {
        List<ResultadoAutomatizacion> resultados = new ArrayList<>();
        resultados.add(ejecutarInicioTorneos());
        resultados.add(ejecutarCierreTorneos());
        resultados.add(ejecutarLimpiezaCache());
        return resultados;
    }

    @Override
    public List<ResultadoAutomatizacion> consultarUltimasEjecuciones() {
        return new ArrayList<>(ultimasEjecuciones.values());
    }
}
