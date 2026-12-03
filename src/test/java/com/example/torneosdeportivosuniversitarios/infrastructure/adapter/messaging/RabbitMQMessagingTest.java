package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.messaging;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarNotificacionUseCase;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.events.InscripcionJugadorEvent;
import com.example.torneosdeportivosuniversitarios.domain.model.events.ResultadoPartidoEvent;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.messaging.RabbitMQEventConsumer;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.messaging.RabbitMQEventPublisherAdapter;
import com.example.torneosdeportivosuniversitarios.infrastructure.config.RabbitMQConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RabbitMQMessagingTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private GestionarNotificacionUseCase gestionarNotificacionUseCase;

    @InjectMocks
    private RabbitMQEventPublisherAdapter publisherAdapter;

    @InjectMocks
    private RabbitMQEventConsumer consumer;

    @Test
    @DisplayName("AMQP Publisher: Publica evento ResultadoPartidoEvent en exchange y routingKey correctos")
    void testPublicarResultadoRegistrado() {
        ResultadoPartidoEvent event = ResultadoPartidoEvent.builder()
                .idPartido(10L)
                .idTorneo(1L)
                .idEquipoLocal(2L)
                .idEquipoVisitante(3L)
                .marcadorLocal(2)
                .marcadorVisitante(1)
                .fechaRegistro(LocalDateTime.now())
                .build();

        publisherAdapter.publicarResultadoRegistrado(event);

        verify(rabbitTemplate, times(1)).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_NAME),
                eq(RabbitMQConfig.ROUTING_KEY_PARTIDO_RESULTADO),
                eq(event)
        );
    }

    @Test
    @DisplayName("AMQP Publisher: Publica evento InscripcionJugadorEvent en exchange y routingKey correctos")
    void testPublicarInscripcionRealizada() {
        InscripcionJugadorEvent event = InscripcionJugadorEvent.builder()
                .idInscripcion(5L)
                .idJugador(100L)
                .idTorneo(1L)
                .dorsal(7)
                .fechaInscripcion(LocalDateTime.now())
                .build();

        publisherAdapter.publicarInscripcionRealizada(event);

        verify(rabbitTemplate, times(1)).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_NAME),
                eq(RabbitMQConfig.ROUTING_KEY_INSCRIPCION_NUEVA),
                eq(event)
        );
    }

    @Test
    @DisplayName("AMQP Consumer: Procesa mensajes recibidos y registra las notificaciones correspondientes")
    void testConsumerProcesaEventos() {
        ResultadoPartidoEvent resultadoEvent = ResultadoPartidoEvent.builder()
                .idPartido(1L)
                .idTorneo(2L)
                .idEquipoLocal(3L)
                .idEquipoVisitante(4L)
                .marcadorLocal(1)
                .marcadorVisitante(0)
                .build();

        InscripcionJugadorEvent inscripcionEvent = InscripcionJugadorEvent.builder()
                .idInscripcion(1L)
                .idJugador(2L)
                .idTorneo(3L)
                .dorsal(10)
                .build();

        consumer.consumirResultadoPartido(resultadoEvent);
        consumer.consumirInscripcionJugador(inscripcionEvent);
        consumer.consumirAuditoria(resultadoEvent);

        verify(gestionarNotificacionUseCase, times(3)).registrar(any(Notificacion.class));
    }
}
