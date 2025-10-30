package com.biomedilab.utility.service.impl;

import com.biomedilab.utility.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${mail.from:noreply@biomedilab.co.id}")
    private String fromAddress;

    @Override
    public void send(String to, String subject, String template, Map<String, Object> data) {
        if (log.isInfoEnabled()) {
            log.info("EmailServiceImpl sending SMTP to={} subject={} template={}", to, subject, template);
        }

        try {
            // Render HTML template from classpath: templates/<template>.html
            String body = renderTemplate(template, data);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);
            if (log.isInfoEnabled()) {
                log.info("EmailServiceImpl SMTP sent to={} subject={}", to, subject);
            }
        } catch (Exception e) {
            if (log.isErrorEnabled()) {
                log.error("EmailServiceImpl SMTP send failed to={} subject={} error={}", to, subject, e.getMessage());
            }
            throw new RuntimeException("SMTP_SEND_FAILED", e);
        }
    }

    private String renderTemplate(String template, Map<String, Object> data) {
        Context ctx = new Context();
        if (data != null) {
            data.forEach((k, v) -> ctx.setVariable(k, v));
        }
        // Provide common defaults
        ctx.setVariable("ttlMinutes", 5);
        ctx.setVariable("currentYear", java.time.Year.now().getValue());
        // Spring Boot Thymeleaf starter maps classpath:/templates/ without prefix in name
        return templateEngine.process(template, ctx);
    }
}