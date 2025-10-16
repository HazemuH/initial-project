package com.bmi.bot.core.whistle.service.impl;

import com.bmi.bot.core.common.client.UtilityEmailClient;
import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.dto.WhistleStatusHistoryResponse;
import com.bmi.bot.core.whistle.entity.WhistleReport;
import com.bmi.bot.core.whistle.entity.WhistleReportStatusHistory;
import com.bmi.bot.core.whistle.repository.WhistleReportRepository;
import com.bmi.bot.core.whistle.repository.WhistleReportStatusHistoryRepository;
import com.bmi.bot.core.whistle.service.CaptchaService;
import com.bmi.bot.core.whistle.service.WhistleService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class WhistleServiceImpl implements WhistleService {

    private final WhistleReportRepository repository;
    private final EntitySpecificationBuilder<WhistleReport> specificationBuilder;
    private final CaptchaService captchaService;
    private final WhistleReportStatusHistoryRepository historyRepository;
    private final UtilityEmailClient emailClient;

    @Value("${captcha.whistle.enabled:true}")
    private boolean captchaEnabled;

    private static final String TICKET_ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    @Override
    @Transactional
    public WhistleReportResponse submit(WhistleReportPublicRequest request, String remoteIp) {
        if (captchaEnabled) {
            if (!captchaService.validate(request.getCaptchaToken(), remoteIp)) {
                throw new IllegalArgumentException("Invalid captcha");
            }
        } else {
            log.info("Captcha disabled by configuration. Skipping captcha validation for whistle submit from {}", remoteIp);
        }
        WhistleReport e = new WhistleReport();
        e.setTicketNo(generateTicket("WB"));
        e.setReporterName(request.getReporterName());
        e.setReporterEmail(request.getReporterEmail());
        e.setReporterPhone(request.getReporterPhone());
        if (request.getCategory() != null) {
            e.setCategory(request.getCategory().name());
        }
        e.setReportedPersonName(request.getReportedPersonName());
        e.setReportedPersonPosition(request.getReportedPersonPosition());
        e.setTimeOfIncident(request.getTimeOfIncident());
        e.setLocation(request.getLocation());
        e.setChronology(request.getChronology());
        e.setNominal(request.getNominal());
        e.setAttachmentFileId(request.getAttachmentFileId());
        e.setStatus("NEED_ACTION");
        WhistleReport saved = repository.save(e);
        log.info("Whistle submitted: ticket={} status={} byPublicIp={} ", saved.getTicketNo(), saved.getStatus(), remoteIp);
        // Notify reporter (best-effort)
        try {
            if (saved.getReporterEmail() != null && !saved.getReporterEmail().isBlank()) {
                java.util.Map<String, Object> data = new java.util.HashMap<>();
                data.put("title", "Konfirmasi Penerimaan Laporan");
                data.put("heading", "Konfirmasi Penerimaan Laporan");
                data.put("ticketNo", saved.getTicketNo());
                data.put("submittedAt", java.time.OffsetDateTime.now().toString());
                emailClient.sendEmail(new String[]{saved.getReporterEmail()}, null, null, "Laporan Whistleblowing diterima", "whistle-accepted", data);
            }
        } catch (Exception ignore) { }
        return toResponse(saved);
    }

    @Override
    public Page<WhistleReportResponse> list(Criteria criteria, Pageable pageable) {
        Page<WhistleReport> page = repository.findAll(criteria.toSpecification(specificationBuilder), pageable);
        return page.map(this::toResponse);
    }

    @Override
    public WhistleReportResponse getById(String id) {
        return repository.findById(id).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional
    public WhistleReportResponse start(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"NEED_ACTION".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        String from = e.getStatus();
        e.setStatus("IN_PROGRESS");
        e.setAdminNote(note);
        WhistleReport saved = repository.save(e);
        persistHistory(saved.getId(), from, saved.getStatus(), note);
        log.info("Whistle transition: id={} ticket={} {} -> {} by={} note={}", saved.getId(), saved.getTicketNo(), from, saved.getStatus(), currentUsername(), note);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public WhistleReportResponse solve(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"IN_PROGRESS".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        String from = e.getStatus();
        e.setStatus("SOLVED");
        e.setAdminNote(note);
        WhistleReport saved = repository.save(e);
        persistHistory(saved.getId(), from, saved.getStatus(), note);
        log.info("Whistle transition: id={} ticket={} {} -> {} by={} note={}", saved.getId(), saved.getTicketNo(), from, saved.getStatus(), currentUsername(), note);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public WhistleReportResponse reject(String id, String reason) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"IN_PROGRESS".equalsIgnoreCase(e.getStatus()) && !"NEED_ACTION".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        String from = e.getStatus();
        e.setStatus("REJECTED");
        e.setAdminNote(reason);
        WhistleReport saved = repository.save(e);
        persistHistory(saved.getId(), from, saved.getStatus(), reason);
        log.info("Whistle transition: id={} ticket={} {} -> {} by={} note={}", saved.getId(), saved.getTicketNo(), from, saved.getStatus(), currentUsername(), reason);
        return toResponse(saved);
    }

    @Override
    public org.springframework.data.domain.Page<WhistleStatusHistoryResponse> listHistory(String id, Pageable pageable) {
        Page<WhistleReportStatusHistory> page = historyRepository.findByReportId(id, pageable);
        return page.map(h -> {
            WhistleStatusHistoryResponse r = new WhistleStatusHistoryResponse();
            r.setId(h.getId());
            r.setReportId(h.getReportId());
            r.setFromStatus(h.getFromStatus());
            r.setToStatus(h.getToStatus());
            r.setNote(h.getNote());
            r.setCreatedBy(h.getCreatedBy());
            r.setCreatedAt(h.getCreatedAt());
            return r;
        });
    }

    private void persistHistory(String reportId, String from, String to, String note) {
        WhistleReportStatusHistory h = new WhistleReportStatusHistory();
        h.setReportId(reportId);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setNote(note);
        historyRepository.save(h);
    }

    private String generateTicket(String prefix) {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(prefix);
        sb.append('-');
        for (int i = 0; i < 8; i++) {
            sb.append(TICKET_ALPHANUM.charAt(rnd.nextInt(TICKET_ALPHANUM.length())));
        }
        return sb.toString();
    }

    private WhistleReportResponse toResponse(WhistleReport e) {
        WhistleReportResponse r = new WhistleReportResponse();
        r.setId(e.getId());
        r.setTicketNo(e.getTicketNo());
        r.setCategory(e.getCategory());
        r.setReportedPersonName(e.getReportedPersonName());
        r.setReportedPersonPosition(e.getReportedPersonPosition());
        r.setTimeOfIncident(e.getTimeOfIncident());
        r.setLocation(e.getLocation());
        r.setChronology(e.getChronology());
        r.setNominal(e.getNominal());
        r.setStatus(e.getStatus());
        r.setAdminNote(e.getAdminNote());
        r.setReporterName(e.getReporterName());
        r.setReporterEmail(e.getReporterEmail());
        r.setReporterPhone(e.getReporterPhone());
        r.setAttachmentFileId(e.getAttachmentFileId());
        r.setCreatedAt(e.getCreatedAt());
        r.setCreatedBy(e.getCreatedBy());
        r.setUpdatedAt(e.getUpdatedAt());
        r.setUpdatedBy(e.getUpdatedBy());
        return r;
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }
}
