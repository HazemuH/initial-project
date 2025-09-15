package com.bmi.bot.core.campaign.service.impl;

import com.bmi.bot.core.campaign.dto.CampaignUrlRequest;
import com.bmi.bot.core.campaign.dto.CampaignUrlResponse;
import com.bmi.bot.core.campaign.entity.CampaignUrl;
import com.bmi.bot.core.campaign.repository.CampaignUrlRepository;
import com.bmi.bot.core.campaign.service.CampaignUrlService;
import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CampaignUrlServiceImpl implements CampaignUrlService {

    private final CampaignUrlRepository repository;
    private final ProductCategoryRepository productCategoryRepository;
    private final EntitySpecificationBuilder<CampaignUrl> specificationBuilder;

    @Override
    public Page<CampaignUrlResponse> list(Criteria criteria, Pageable pageable) {
        Page<CampaignUrl> page = repository.findAll(criteria.toSpecification(specificationBuilder), pageable);
        return page.map(this::toResponse);
    }

    @Override
    public CampaignUrlResponse getById(String id) {
        return repository.findById(id).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional
    public CampaignUrlResponse create(CampaignUrlRequest request) {
        CampaignUrl entity = new CampaignUrl();
        apply(entity, request);
        entity.setGeneratedUrl(generateUrl(entity));
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public CampaignUrlResponse update(String id, CampaignUrlRequest request) {
        CampaignUrl entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + id));
        apply(entity, request);
        entity.setGeneratedUrl(generateUrl(entity));
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(String id) {
        repository.deleteById(id);
    }

    private void apply(CampaignUrl entity, CampaignUrlRequest r) {
        ProductCategory category = productCategoryRepository.findById(r.getProductCategoryId())
            .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + r.getProductCategoryId()));
        entity.setProductCategory(category);
        entity.setName(r.getName());
        entity.setBaseUrl(r.getBaseUrl());
        entity.setUtmSource(r.getUtmSource());
        entity.setUtmMedium(r.getUtmMedium());
        entity.setUtmCampaign(r.getUtmCampaign());
        entity.setUtmContent(r.getUtmContent());
        entity.setUtmTerm(r.getUtmTerm());
        entity.setStartDate(r.getStartDate());
        entity.setEndDate(r.getEndDate());
        entity.setStatus(Boolean.TRUE.equals(r.getActive()) ? "ACTIVE" : "INACTIVE");
        entity.setIsActive(Boolean.TRUE.equals(r.getActive()));
    }

    private String generateUrl(CampaignUrl e) {
        StringBuilder sb = new StringBuilder(e.getBaseUrl());
        if (!e.getBaseUrl().contains("?")) {
            sb.append("?");
        } else if (!e.getBaseUrl().endsWith("&")) {
            sb.append("&");
        }
        append(sb, "utm_source", e.getUtmSource());
        append(sb, "utm_medium", e.getUtmMedium());
        append(sb, "utm_campaign", e.getUtmCampaign());
        if (e.getUtmContent() != null) {
            append(sb, "utm_content", e.getUtmContent());
        }
        if (e.getUtmTerm() != null) {
            append(sb, "utm_term", e.getUtmTerm());
        }
        return sb.toString();
    }

    private void append(StringBuilder sb, String key, String value) {
        if (sb.charAt(sb.length() - 1) != '?' && sb.charAt(sb.length() - 1) != '&') {
            sb.append('&');
        }
        sb.append(key).append('=').append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    private CampaignUrlResponse toResponse(CampaignUrl e) {
        CampaignUrlResponse r = new CampaignUrlResponse();
        r.setId(e.getId());
        ProductCategoryResponse pc = new ProductCategoryResponse();
        pc.setId(e.getProductCategory().getId());
        pc.setCode(e.getProductCategory().getCode());
        pc.setName(e.getProductCategory().getName());
        pc.setIsActive(e.getProductCategory().getIsActive());
        r.setProductCategory(pc);
        r.setName(e.getName());
        r.setBaseUrl(e.getBaseUrl());
        r.setGeneratedUrl(e.getGeneratedUrl());
        r.setUtmSource(e.getUtmSource());
        r.setUtmMedium(e.getUtmMedium());
        r.setUtmCampaign(e.getUtmCampaign());
        r.setUtmContent(e.getUtmContent());
        r.setUtmTerm(e.getUtmTerm());
        r.setStartDate(e.getStartDate());
        r.setEndDate(e.getEndDate());
        r.setTotalConversion(e.getTotalConversion());
        r.setStatus(e.getStatus());
        r.setIsActive(e.getIsActive());
        return r;
    }
}
