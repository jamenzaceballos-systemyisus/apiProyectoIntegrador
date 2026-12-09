package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.messaging;

import com.example.torneosdeportivosuniversitarios.domain.model.events.InscripcionJugadorEvent;
import com.example.torneosdeportivosuniversitarios.domain.model.events.ResultadoPartidoEvent;
import com.example.torneosdeportivosuniversitarios.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQEventConsumer.class);

    /**
     * Consumidor de eventos de resultados de partidos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_PARTIDOS)
    public void consumirResultadoPartido(ResultadoPartidoEvent event) {
        log.info("Mensaje recibido en cola '{}': resultado partido ID {} (torneo ID {}), marcador {} - {}",
                RabbitMQConfig.QUEUE_PARTIDOS,
                event.getIdPartido(),
                event.getIdTorneo(),
                event.getMarcadorLocal(),
                event.getMarcadorVisitante());
    }

    /**
     * Consumidor de eventos de inscripción de jugadores en torneos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_INSCRIPCIONES)
    public void consumirInscripcionJugador(InscripcionJugadorEvent event) {
        log.info("Mensaje recibido en cola '{}': inscripción ID {} (jugador ID {}, torneo ID {}, dorsal #{})",
                RabbitMQConfig.QUEUE_INSCRIPCIONES,
                event.getIdInscripcion(),
                event.getIdJugador(),
                event.getIdTorneo(),
                event.getDorsal());
    }

    /**
     * Consumidor general de auditoría para todos los eventos del sistema de torneos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_AUDITORIA)
    public void consumirAuditoria(Object event) {
        log.info("Evento auditado en cola '{}': {}",
                RabbitMQConfig.QUEUE_AUDITORIA, event);
    }
}
