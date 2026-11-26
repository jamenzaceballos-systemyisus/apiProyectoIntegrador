package com.uniajc.torneos.application.port.out;

import com.uniajc.torneos.domain.model.events.InscripcionJugadorEvent;
import com.uniajc.torneos.domain.model.events.ResultadoPartidoEvent;

public interface TorneoEventPublisherPort {
    void publicarResultadoRegistrado(ResultadoPartidoEvent event);
    void publicarInscripcionRealizada(InscripcionJugadorEvent event);
}
