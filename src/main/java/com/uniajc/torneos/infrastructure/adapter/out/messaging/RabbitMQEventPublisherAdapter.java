package com.uniajc.torneos.infrastructure.adapter.out.messaging;

import com.uniajc.torneos.application.port.out.TorneoEventPublisherPort;
import com.uniajc.torneos.domain.model.events.InscripcionJugadorEvent;
import com.uniajc.torneos.domain.model.events.ResultadoPartidoEvent;
import com.uniajc.torneos.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventPublisherAdapter implements TorneoEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQEventPublisherAdapter.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQEventPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publicarResultadoRegistrado(ResultadoPartidoEvent event) {
        try {
            log.info("[AMQP-PUBLISHER] Publicando evento ResultadoPartidoEvent en exchange '{}' con routingKey '{}': {}",
                    RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY_PARTIDO_RESULTADO, event);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY_PARTIDO_RESULTADO,
                    event
            );
        } catch (Exception e) {
            log.error("[AMQP-PUBLISHER] Error al enviar mensaje a RabbitMQ (ResultadoPartidoEvent): {}", e.getMessage());
        }
    }

    @Override
    public void publicarInscripcionRealizada(InscripcionJugadorEvent event) {
        try {
            log.info("[AMQP-PUBLISHER] Publicando evento InscripcionJugadorEvent en exchange '{}' con routingKey '{}': {}",
                    RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY_INSCRIPCION_NUEVA, event);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY_INSCRIPCION_NUEVA,
                    event
            );
        } catch (Exception e) {
            log.error("[AMQP-PUBLISHER] Error al enviar mensaje a RabbitMQ (InscripcionJugadorEvent): {}", e.getMessage());
        }
    }
}
