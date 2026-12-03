package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.messaging;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarNotificacionUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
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

    private final GestionarNotificacionUseCase gestionarNotificacionUseCase;

    public RabbitMQEventConsumer(GestionarNotificacionUseCase gestionarNotificacionUseCase) {
        this.gestionarNotificacionUseCase = gestionarNotificacionUseCase;
    }

    /**
     * Consumidor de eventos de resultados de partidos.
     * Procesa y registra notificaciones para equipos, estudiantes y estadísticas.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_PARTIDOS)
    public void consumirResultadoPartido(ResultadoPartidoEvent event) {
        log.info("[AMQP-CONSUMER] <<< Mensaje recibido de la cola '{}': Resultado registrado para Partido ID {} (Torneo ID {}). Marcador: {} - {}",
                RabbitMQConfig.QUEUE_PARTIDOS,
                event.getIdPartido(),
                event.getIdTorneo(),
                event.getMarcadorLocal(),
                event.getMarcadorVisitante());

        gestionarNotificacionUseCase.registrar(Notificacion.builder()
                .tipo(TipoNotificacion.RESULTADO_PARTIDO)
                .titulo("Resultado registrado en partido #" + event.getIdPartido())
                .mensaje("Torneo #" + event.getIdTorneo() + " - Equipos " + event.getIdEquipoLocal()
                        + " vs " + event.getIdEquipoVisitante() + " finalizaron "
                        + event.getMarcadorLocal() + " - " + event.getMarcadorVisitante())
                .destinatario("GENERAL")
                .referenciaId(event.getIdPartido())
                .build());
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

        gestionarNotificacionUseCase.registrar(Notificacion.builder()
                .tipo(TipoNotificacion.INSCRIPCION_JUGADOR)
                .titulo("Nueva inscripción confirmada #" + event.getIdInscripcion())
                .mensaje("Jugador #" + event.getIdJugador() + " inscrito en torneo #" + event.getIdTorneo()
                        + " con dorsal #" + event.getDorsal())
                .destinatario("JUGADOR_" + event.getIdJugador())
                .referenciaId(event.getIdInscripcion())
                .build());
    }

    /**
     * Consumidor general de auditoría para todos los eventos del sistema de torneos.
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_AUDITORIA)
    public void consumirAuditoria(Object event) {
        log.info("[AMQP-AUDITORIA] <<< Evento auditado en cola '{}': {}",
                RabbitMQConfig.QUEUE_AUDITORIA, event);

        gestionarNotificacionUseCase.registrar(Notificacion.builder()
                .tipo(TipoNotificacion.AUDITORIA)
                .titulo("Evento auditado en mensajería AMQP")
                .mensaje(String.valueOf(event))
                .destinatario("ROLE_ADMIN")
                .build());
    }
}
