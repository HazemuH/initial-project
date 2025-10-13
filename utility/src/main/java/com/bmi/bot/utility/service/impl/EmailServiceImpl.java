package com.bmi.bot.utility.service.impl;

import com.bmi.bot.utility.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${mail.from:noreply@mayapada.bot}")
    private String fromAddress;

    @Override
    public void send(String to, String subject, String template, Map<String, Object> data) {
        if (log.isInfoEnabled()) {
            log.info("EmailServiceImpl sending SMTP to={} subject={} template={}", to, subject, template);
        }

        try {
            // Minimal templating: inline text fallback using provided data
            String body = buildBody(template, data);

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

    private String buildBody(String template, Map<String, Object> data) {
        // Simple HTML fallback; integrate real templating if needed
        String otp = data != null ? String.valueOf(data.getOrDefault("otp", "")) : "";
        String appNo = data != null ? String.valueOf(data.getOrDefault("applicationNumber", "")) : "";
        return "<html><body>"
                + "<p>Kode OTP Anda: <b>" + otp + "</b></p>"
                + (appNo.isEmpty() ? "" : "<p>No. Aplikasi: " + appNo + "</p>")
                + "<p>Template: " + template + "</p>"
                + "</body></html>";
    }
}