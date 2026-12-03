package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.events.InscripcionJugadorEvent;
import com.example.torneosdeportivosuniversitarios.domain.model.events.ResultadoPartidoEvent;

public interface TorneoEventPublisherPort {
    void publicarResultadoRegistrado(ResultadoPartidoEvent event);
    void publicarInscripcionRealizada(InscripcionJugadorEvent event);
}
