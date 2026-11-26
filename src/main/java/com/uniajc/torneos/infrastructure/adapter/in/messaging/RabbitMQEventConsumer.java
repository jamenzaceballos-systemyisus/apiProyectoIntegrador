package com.uniajc.torneos.infrastructure.adapter.in.messaging;

import com.uniajc.torneos.domain.model.events.InscripcionJugadorEvent;
import com.uniajc.torneos.domain.model.events.ResultadoPartidoEvent;
import com.uniajc.torneos.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQEventConsumer.class);

    /**
     * Consumidor de eventos de resultados de partidos.
     * Procesa notificaciones a directores técnicos, estudiantes y estadísticas.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_PARTIDOS)
    public void consumirResultadoPartido(ResultadoPartidoEvent event) {
        log.info("[AMQP-CONSUMER] <<< Mensaje recibido de la cola '{}': Resultado registrado para Partido ID {} (Torneo ID {}). Marcador: {} - {}",
                RabbitMQConfig.QUEUE_PARTIDOS,
                event.getIdPartido(),
                event.getIdTorneo(),
                event.getMarcadorLocal(),
                event.getMarcadorVisitante());
        // Simulación de procesamiento de notificación y recálculo asíncrono
        log.info("[AMQP-CONSUMER] Notificación asíncrona enviada a los equipos {} y {}.",
                event.getIdEquipoLocal(), event.getIdEquipoVisitante());
    }

    /**
     * Consumidor de eventos de inscripción de jugadores en torneos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_INSCRIPCIONES)
    public void consumirInscripcionJugador(InscripcionJugadorEvent event) {
        log.info("[AMQP-CONSUMER] <<< Mensaje recibido de la cola '{}': Inscripción ID {} - Jugador ID {} inscrito en Torneo ID {} con dorsal #{}",
                RabbitMQConfig.QUEUE_INSCRIPCIONES,
                event.getIdInscripcion(),
                event.getIdJugador(),
                event.getIdTorneo(),
                event.getDorsal());
        log.info("[AMQP-CONSUMER] Correo de confirmación enviado exitosamente al estudiante.");
    }

    /**
     * Consumidor general de auditoría para todos los eventos del sistema de torneos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_AUDITORIA)
    public void consumirAuditoria(Object event) {
        log.info("[AMQP-AUDITORIA] <<< Evento auditado en cola '{}': {}",
                RabbitMQConfig.QUEUE_AUDITORIA, event);
    }
}
