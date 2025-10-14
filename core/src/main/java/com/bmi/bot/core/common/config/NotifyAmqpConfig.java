package com.bmi.bot.core.common.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class NotifyAmqpConfig {

    @Value("${NOTIFY_EXCHANGE:bot.notify.exchange}")
    private String notifyExchangeName;

    @Bean
    public DirectExchange notifyExchange() {
        return new DirectExchange(notifyExchangeName, true, false);
    }
}


