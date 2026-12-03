package com.example.torneosdeportivosuniversitarios.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "torneos.exchange";

    public static final String QUEUE_PARTIDOS = "torneos.partidos.queue";
    public static final String QUEUE_INSCRIPCIONES = "torneos.inscripciones.queue";
    public static final String QUEUE_AUDITORIA = "torneos.auditoria.queue";

    public static final String ROUTING_KEY_PARTIDO_RESULTADO = "torneos.partido.resultado";
    public static final String ROUTING_KEY_INSCRIPCION_NUEVA = "torneos.inscripcion.nueva";
    public static final String ROUTING_KEY_AUDITORIA = "torneos.#";

    @Bean
    public TopicExchange torneosExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue partidosQueue() {
        return QueueBuilder.durable(QUEUE_PARTIDOS).build();
    }

    @Bean
    public Queue inscripcionesQueue() {
        return QueueBuilder.durable(QUEUE_INSCRIPCIONES).build();
    }

    @Bean
    public Queue auditoriaQueue() {
        return QueueBuilder.durable(QUEUE_AUDITORIA).build();
    }

    @Bean
    public Binding bindingPartidos(Queue partidosQueue, TopicExchange torneosExchange) {
        return BindingBuilder.bind(partidosQueue).to(torneosExchange).with(ROUTING_KEY_PARTIDO_RESULTADO);
    }

    @Bean
    public Binding bindingInscripciones(Queue inscripcionesQueue, TopicExchange torneosExchange) {
        return BindingBuilder.bind(inscripcionesQueue).to(torneosExchange).with(ROUTING_KEY_INSCRIPCION_NUEVA);
    }

    @Bean
    public Binding bindingAuditoria(Queue auditoriaQueue, TopicExchange torneosExchange) {
        return BindingBuilder.bind(auditoriaQueue).to(torneosExchange).with(ROUTING_KEY_AUDITORIA);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
