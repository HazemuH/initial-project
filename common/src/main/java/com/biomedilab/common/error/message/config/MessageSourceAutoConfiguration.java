package com.biomedilab.common.error.message.config;

import com.biomedilab.common.error.message.MessageSourceService;
import com.biomedilab.common.error.message.impl.MessageSourceServiceImpl;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;

@Configuration
public class MessageSourceAutoConfiguration {

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames("classpath:i18n/messages", "classpath:i18n/common-messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.toString());
        return messageSource;
    }

    @Bean
    public MessageSourceService messageSourceService(MessageSource messageSource) {
        return new MessageSourceServiceImpl(messageSource);
    }
}
