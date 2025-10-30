package com.biomedilab.utility.notify;

import com.biomedilab.utility.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotifyEmailListener {

    private final EmailService emailService;

    @Value("${NOTIFY_EMAIL_QUEUE:biomedilab.notify.email}")
    private String emailQueue;

    @RabbitListener(queues = "${NOTIFY_EMAIL_QUEUE:biomedilab.notify.email}")
    public void onMessage(@Payload Map<String, Object> body,
                          @Header(name = "x-id", required = false) String id) {
        try {
            String to = (String) body.getOrDefault("to", null);
            String subject = (String) body.getOrDefault("subject", "OTP");
            String template = (String) body.getOrDefault("template", "status-otp");
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) body.get("data");
            emailService.send(to, subject, template, data);
        } catch (Exception e) {
            if (log.isErrorEnabled()) {
                log.error("Failed processing notify email message: {}", e.getMessage());
            }
            throw e;
        }
    }
}


