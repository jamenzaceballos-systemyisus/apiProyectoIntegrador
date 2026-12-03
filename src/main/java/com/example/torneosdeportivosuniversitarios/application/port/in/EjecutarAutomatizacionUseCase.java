package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.ResultadoAutomatizacion;

import java.util.List;

public interface EjecutarAutomatizacionUseCase {
    ResultadoAutomatizacion ejecutarInicioTorneos();
    ResultadoAutomatizacion ejecutarCierreTorneos();
    ResultadoAutomatizacion ejecutarLimpiezaCache();
    List<ResultadoAutomatizacion> ejecutarTodas();
    List<ResultadoAutomatizacion> consultarUltimasEjecuciones();
}
