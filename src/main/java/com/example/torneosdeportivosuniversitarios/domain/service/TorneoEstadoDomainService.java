package com.example.torneosdeportivosuniversitarios.domain.service;

import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;

import java.time.LocalDate;

/**
 * Servicio de dominio puro para reglas de transición de estado y vigencia de torneos.
 */
public class TorneoEstadoDomainService {

    public boolean debeIniciarAutomaticamente(Torneo torneo, LocalDate fechaReferencia) {
        if (torneo == null || fechaReferencia == null) {
            return false;
        }
        return torneo.getEstado() == EstadoTorneo.PLANIFICADO
                && torneo.getFechaInicio() != null
                && !torneo.getFechaInicio().isAfter(fechaReferencia);
    }

    public boolean debeFinalizarAutomaticamente(Torneo torneo, LocalDate fechaReferencia) {
        if (torneo == null || fechaReferencia == null) {
            return false;
        }
        return torneo.getEstado() == EstadoTorneo.EN_CURSO
                && torneo.getFechaFin() != null
                && torneo.getFechaFin().isBefore(fechaReferencia);
    }

    public void validarRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            throw new ReglaNegocioException("Las fechas de inicio y fin del torneo son obligatorias.");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new ReglaNegocioException("La fecha de fin del torneo no puede ser anterior a la fecha de inicio.");
        }
    }
}
