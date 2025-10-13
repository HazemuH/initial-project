package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.common.client.UtilityEmailClient;
import com.bmi.bot.core.publicapi.dto.StatusCheckRequest;
import com.bmi.bot.core.publicapi.dto.StatusOtpSendRequest;
import com.bmi.bot.core.publicapi.dto.StatusResponse;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository;
import com.bmi.bot.core.publicapi.service.PublicStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PublicStatusServiceImpl implements PublicStatusService {

    private final CustomerApplicationRepository customerApplicationRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final UtilityEmailClient utilityEmailClient;

    @Value("${status.otp.ttl-seconds:300}")
    private int otpTtlSeconds;

    @Value("${status.otp.resend-cooldown-seconds:60}")
    private int resendCooldownSeconds;

    @Value("${status.email.template:status-otp}")
    private String emailTemplate;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public void sendOtp(String categoryCode, StatusOtpSendRequest request, String clientIp) {
        String appNo = normalize(request.getApplicationNumber());
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (log.isInfoEnabled()) {
            log.info("PublicStatusService.sendOtp start categoryCode={}, appNo={}, email={}, ip={}",
                    categoryCode, appNo, email, clientIp);
        }

        Optional<CustomerApplication> appOpt = customerApplicationRepository.findByApplicationNo(appNo);
        if (appOpt.isEmpty()) {
            // Do not reveal existence; just no-op to avoid enumeration
            if (log.isWarnEnabled()) {
                log.warn("PublicStatusService.sendOtp application not found appNo={}", appNo);
            }
            return;
        }

        String otpKey = buildOtpKey(categoryCode, appNo, email);
        String cooldownKey = otpKey + ":cd";

        Boolean cooling = stringRedisTemplate.hasKey(cooldownKey);
        if (Boolean.TRUE.equals(cooling)) {
            if (log.isInfoEnabled()) {
                log.info("PublicStatusService.sendOtp cooldown active key={} seconds={}", cooldownKey, resendCooldownSeconds);
            }
            return; // respect cooldown silently
        }

        String otp = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        stringRedisTemplate.opsForValue().set(otpKey, otp, Duration.ofSeconds(otpTtlSeconds));
        stringRedisTemplate.opsForValue().set(cooldownKey, "1", Duration.ofSeconds(resendCooldownSeconds));
        if (log.isDebugEnabled()) {
            log.debug("PublicStatusService.sendOtp stored OTP ttlSeconds={} otpKeyHash={} (value hidden)", otpTtlSeconds, otpKey.hashCode());
        }

        try {
            utilityEmailClient.sendEmail(new String[]{email}, null, null,
                "Your OTP Code",
                emailTemplate,
                Map.of("otp", otp, "applicationNumber", appNo));
            if (log.isInfoEnabled()) {
                log.info("PublicStatusService.sendOtp email enqueued to utility email={} appNo={} template={}", email, appNo, emailTemplate);
            }
        } catch (Exception e) {
            if (log.isWarnEnabled()) {
                log.warn("PublicStatusService.sendOtp failed to enqueue email appNo={} email={} error={}", appNo, email, e.getMessage());
            }
        }
    }

    @Override
    public StatusResponse checkStatus(String categoryCode, StatusCheckRequest request) {
        String appNo = normalize(request.getApplicationNumber());
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String otpKey = buildOtpKey(categoryCode, appNo, email);
        String stored = stringRedisTemplate.opsForValue().get(otpKey);
        if (stored == null || !stored.equals(request.getOtp())) {
            throw new IllegalArgumentException("OTP_INVALID");
        }

        var app = customerApplicationRepository.findByApplicationNo(appNo).orElse(null);
        if (app == null) {
            throw new IllegalArgumentException("APPLICATION_NOT_FOUND");
        }

        StatusResponse res = new StatusResponse();
        res.setApplicationNumber(appNo);
        res.setProduct(categoryCode.equalsIgnoreCase("cc") ? "CC" : "PL");
        res.setProductName(categoryCode.equalsIgnoreCase("cc") ? "Credit Card" : "Personal Loan");
        res.setStatus(app.getStatus());
        res.setCustomerStatus(mapCustomerStatus(app.getStatus()));
        res.setStatusLabel(buildStatusLabel(res.getCustomerStatus()));
        res.setStage(null);
        res.setLastUpdatedAt(Optional.ofNullable(app.getUpdatedAt())
            .map(t -> t.atOffset(java.time.ZoneOffset.UTC).toString())
            .orElse(OffsetDateTime.now().toString()));

        // customerName extracted best effort from payload
        try {
            String payload = app.getPayloadJson();
            if (payload != null && payload.contains("fullName")) {
                // naive extraction to avoid heavy parsing cost
                int i = payload.indexOf("fullName\":\"");
                if (i > 0) {
                    int s = i + 12;
                    int e = payload.indexOf('"', s);
                    if (e > s) res.setCustomerName(payload.substring(s, e));
                }
            }
        } catch (Exception ignore) { }

        return res;
    }

    private String buildOtpKey(String categoryCode, String appNo, String email) {
        return "status:otp:" + categoryCode.toLowerCase(Locale.ROOT) + ":" + appNo + ":" + email;
    }

    private String normalize(String appNo) {
        return appNo == null ? null : appNo.trim();
    }

    private String mapCustomerStatus(String internal) {
        if (internal == null) return "IN_PROGRESS";
        String s = internal.toUpperCase(Locale.ROOT);
        if ("APPROVED".equals(s)) return "APPROVED";
        if ("REJECTED".equals(s)) return "REJECTED";
        return "IN_PROGRESS";
    }

    private String buildStatusLabel(String customerStatus) {
        return switch (customerStatus) {
            case "APPROVED" -> "Disetujui";
            case "REJECTED" -> "Ditolak";
            default -> "Sedang Diproses";
        };
    }
}


