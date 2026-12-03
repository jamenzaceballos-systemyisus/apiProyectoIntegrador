package com.example.torneosdeportivosuniversitarios.domain.service;

import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TorneoEstadoDomainServiceTest {

    private final TorneoEstadoDomainService domainService = new TorneoEstadoDomainService();

    @Test
    @DisplayName("Dominio: Torneo PLANIFICADO con fechaInicio <= hoy debe iniciar automáticamente")
    void testDebeIniciarAutomaticamente() {
        LocalDate hoy = LocalDate.now();
        Torneo torneo = Torneo.builder()
                .estado(EstadoTorneo.PLANIFICADO)
                .fechaInicio(hoy)
                .fechaFin(hoy.plusDays(10))
                .build();

        assertTrue(domainService.debeIniciarAutomaticamente(torneo, hoy));
    }

    @Test
    @DisplayName("Dominio: Torneo EN_CURSO con fechaFin < hoy debe finalizar automáticamente")
    void testDebeFinalizarAutomaticamente() {
        LocalDate hoy = LocalDate.now();
        Torneo torneo = Torneo.builder()
                .estado(EstadoTorneo.EN_CURSO)
                .fechaInicio(hoy.minusDays(15))
                .fechaFin(hoy.minusDays(1))
                .build();

        assertTrue(domainService.debeFinalizarAutomaticamente(torneo, hoy));
    }

    @Test
    @DisplayName("Dominio: Valida que fechaFin no sea anterior a fechaInicio")
    void testValidarRangoFechasInvalido() {
        LocalDate hoy = LocalDate.now();
        assertThrows(ReglaNegocioException.class,
                () -> domainService.validarRangoFechas(hoy, hoy.minusDays(1)));
    }
}
