package com.gestorbancario.clientes.infrastructure.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    public static final String EXCHANGE = "clientes.events";
    public static final String QUEUE = "cuentas.clientes.queue";
    public static final String DEAD_EXCHANGE = "clientes.events.dlx";
    public static final String DEAD_QUEUE = "cuentas.clientes.dlq";

    @Bean
    public Declarables clienteTopology() {

        TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);
        TopicExchange deadExchange = new TopicExchange(DEAD_EXCHANGE, true, false);

        Queue queue = QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DEAD_EXCHANGE)
                .deadLetterRoutingKey(DEAD_QUEUE)
                .build();

        Queue deadQueue = QueueBuilder.durable(DEAD_QUEUE).build();

        Binding creados = BindingBuilder.bind(queue).to(exchange).with("cliente.creado");
        Binding actualizados = BindingBuilder.bind(queue).to(exchange).with("cliente.actualizado");
        Binding eliminados = BindingBuilder.bind(queue).to(exchange).with("cliente.eliminado");
        Binding errores = BindingBuilder.bind(deadQueue).to(deadExchange).with(DEAD_QUEUE);

        return new Declarables(exchange, deadExchange, queue, deadQueue,
                creados, actualizados, eliminados, errores);

    }

}
