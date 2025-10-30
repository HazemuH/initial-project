package com.biomedilab.utility.notify;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class NotifyAmqpConfig {

    @Value("${NOTIFY_EXCHANGE:biomedilab.notify.exchange}")
    private String notifyExchangeName;

    @Value("${NOTIFY_EMAIL_QUEUE:biomedilab.notify.email}")
    private String emailQueueName;

    @Value("${NOTIFY_EMAIL_ROUTING_KEY:email.send}")
    private String emailRoutingKey;

    @Bean
    public DirectExchange notifyExchange() {
        return new DirectExchange(notifyExchangeName, true, false);
    }

    @Bean
    public Queue notifyEmailQueue() {
        return new Queue(emailQueueName, true);
    }

    @Bean
    public Binding notifyEmailBinding(Queue notifyEmailQueue, DirectExchange notifyExchange) {
        return BindingBuilder.bind(notifyEmailQueue).to(notifyExchange).with(emailRoutingKey);
    }
}


