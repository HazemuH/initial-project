package com.bmi.bot.core.whistle.service.impl;

import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.entity.WhistleReport;
import com.bmi.bot.core.whistle.repository.WhistleReportRepository;
import com.bmi.bot.core.whistle.service.CaptchaService;
import com.bmi.bot.core.whistle.service.WhistleService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class WhistleServiceImpl implements WhistleService {

    private final WhistleReportRepository repository;
    private final ProductCategoryRepository productCategoryRepository;
    private final EntitySpecificationBuilder<WhistleReport> specificationBuilder;
    private final CaptchaService captchaService;

    private static final String TICKET_ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    @Override
    @Transactional
    public WhistleReportResponse submit(WhistleReportPublicRequest request, String remoteIp) {
        if (!captchaService.validate(request.getCaptchaToken(), remoteIp)) {
            throw new IllegalArgumentException("Invalid captcha");
        }
        WhistleReport e = new WhistleReport();
        e.setTicketNo(generateTicket("WB"));
        if (request.getProductCategoryCode() != null) {
            ProductCategory pc = productCategoryRepository.findByCode(request.getProductCategoryCode()).orElse(null);
            e.setProductCategory(pc);
        }
        e.setReporterName(request.getReporterName());
        e.setReporterEmail(request.getReporterEmail());
        e.setReporterPhone(request.getReporterPhone());
        e.setCategory(request.getCategory());
        e.setReportedPersonName(request.getReportedPersonName());
        e.setReportedPersonPosition(request.getReportedPersonPosition());
        e.setTimeOfIncident(request.getTimeOfIncident());
        e.setLocation(request.getLocation());
        e.setChronology(request.getChronology());
        e.setNominal(request.getNominal());
        e.setAttachmentFileId(request.getAttachmentFileId());
        e.setStatus("NEW");
        return toResponse(repository.save(e));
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
        e.setStatus("IN_PROGRESS");
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public WhistleReportResponse retriage(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"IN_PROGRESS".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        e.setStatus("NEED_ACTION");
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public WhistleReportResponse solve(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"IN_PROGRESS".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        e.setStatus("SOLVED");
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public WhistleReportResponse reject(String id, String reason) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"IN_PROGRESS".equalsIgnoreCase(e.getStatus()) && !"NEED_ACTION".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        e.setStatus("REJECTED");
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public WhistleReportResponse reopen(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"SOLVED".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        e.setStatus("IN_PROGRESS");
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public WhistleReportResponse reconsider(String id, String note) {
        WhistleReport e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
        if (!"REJECTED".equalsIgnoreCase(e.getStatus())) throw new IllegalArgumentException("Invalid transition");
        e.setStatus("IN_PROGRESS");
        return toResponse(repository.save(e));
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
        if (e.getProductCategory() != null) {
            com.bmi.bot.core.product.dto.ProductCategoryResponse pc = new com.bmi.bot.core.product.dto.ProductCategoryResponse();
            pc.setId(e.getProductCategory().getId());
            pc.setCode(e.getProductCategory().getCode());
            pc.setName(e.getProductCategory().getName());
            pc.setIsActive(e.getProductCategory().getIsActive());
            r.setProductCategory(pc);
        }
        r.setCategory(e.getCategory());
        r.setReportedPersonName(e.getReportedPersonName());
        r.setReportedPersonPosition(e.getReportedPersonPosition());
        r.setTimeOfIncident(e.getTimeOfIncident());
        r.setLocation(e.getLocation());
        r.setChronology(e.getChronology());
        r.setNominal(e.getNominal());
        r.setStatus(e.getStatus());
        r.setReporterName(e.getReporterName());
        r.setReporterEmail(e.getReporterEmail());
        r.setReporterPhone(e.getReporterPhone());
        r.setAttachmentFileId(e.getAttachmentFileId());
        return r;
    }
}
