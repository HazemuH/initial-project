package com.biomedilab.core.common.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UtilityEmailClient {

    private final RabbitTemplate rabbitTemplate;

    @Value("${NOTIFY_EXCHANGE:biomedilab.notify.exchange}")
    private String notifyExchange;

    @Value("${NOTIFY_EMAIL_ROUTING_KEY:email.send}")
    private String emailRoutingKey;

    public void sendEmail(String[] to, String[] cc, String[] bcc, String subject, String template, Map<String, Object> data) {
        try {
            Map<String, Object> message = new HashMap<>();
            String primaryTo = (to != null && to.length > 0) ? to[0] : null;
            message.put("to", primaryTo);
            message.put("cc", cc);
            message.put("bcc", bcc);
            message.put("subject", subject);
            message.put("template", template);
            message.put("data", data);
            if (log.isInfoEnabled()) {
                log.info("UtilityEmailClient publishing email exchange={} routingKey={} to={} subject={} template={}",
                        notifyExchange, emailRoutingKey, primaryTo, subject, template);
            }
            rabbitTemplate.convertAndSend(notifyExchange, emailRoutingKey, message);
            if (log.isDebugEnabled()) {
                log.debug("UtilityEmailClient published message size={} keys={}", message.size(), message.keySet());
            }
        } catch (Exception ex) {
            if (log.isErrorEnabled()) {
                log.error("UtilityEmailClient failed to enqueue email exchange={} routingKey={} error={}",
                        notifyExchange, emailRoutingKey, ex.getMessage());
            }
        }
    }
}


