package com.biomedilab.core.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class AuditAmqpConfig {

    @Value("${AUDIT_EXCHANGE:biomedilab.audit.exchange}")
    private String auditExchangeName;

    @Value("${AUDIT_QUEUE:biomedilab.audit.queue}")
    private String auditQueueName;

    @Value("${AUDIT_ROUTING_KEY:biomedilab.audit.key}")
    private String auditRoutingKey;

    @Bean
    public DirectExchange auditExchange() {
        return new DirectExchange(auditExchangeName, true, false);
    }

    @Bean
    public Queue auditQueue() {
        return new Queue(auditQueueName, true);
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, DirectExchange auditExchange) {
        return BindingBuilder.bind(auditQueue).to(auditExchange).with(auditRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}


