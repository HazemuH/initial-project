package com.bmi.bot.core.referral.service.impl;

import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.referral.dto.ReferralRequest;
import com.bmi.bot.core.referral.dto.ReferralResponse;
import com.bmi.bot.core.referral.entity.Referral;
import com.bmi.bot.core.referral.repository.ReferralRepository;
import com.bmi.bot.core.referral.service.ReferralService;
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
public class ReferralServiceImpl implements ReferralService {

    private final ReferralRepository repository;
    private final ProductCategoryRepository productCategoryRepository;
    private final EntitySpecificationBuilder<Referral> specificationBuilder;

    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    @Override
    public Page<ReferralResponse> list(Criteria criteria, Pageable pageable) {
        Page<Referral> page = repository.findAll(criteria.toSpecification(specificationBuilder), pageable);
        return page.map(this::toResponse);
    }

    @Override
    public ReferralResponse getById(String id) {
        return repository.findById(id).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional
    public ReferralResponse create(ReferralRequest request) {
        Referral e = new Referral();
        apply(e, request, true);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public ReferralResponse update(String id, ReferralRequest request) {
        Referral e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Referral not found: " + id));
        apply(e, request, false);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        repository.deleteById(id);
    }

    @Override
    public String generateCode(String prefix, int length) {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(prefix != null ? prefix : "");
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUM.charAt(rnd.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    private void apply(Referral e, ReferralRequest r, boolean creating) {
        ProductCategory pc = productCategoryRepository.findById(r.getProductCategoryId())
            .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + r.getProductCategoryId()));
        e.setProductCategory(pc);
        e.setReferralName(r.getReferralName());
        String code = r.getReferralCode();
        if (creating && (code == null || code.isBlank())) {
            code = generateCode("ABC", 5);
        }
        e.setReferralCode(code);
        e.setCampaignPartner(r.getCampaignPartner());
        e.setSalesId(r.getSalesId());
        e.setPicEmail(r.getPicEmail());
        e.setDescription(r.getDescription());
        e.setStatus(Boolean.TRUE.equals(r.getActive()) ? "ACTIVE" : "INACTIVE");
        e.setIsActive(Boolean.TRUE.equals(r.getActive()));
    }

    private ReferralResponse toResponse(Referral e) {
        ReferralResponse r = new ReferralResponse();
        r.setId(e.getId());
        ProductCategoryResponse pc = new ProductCategoryResponse();
        pc.setId(e.getProductCategory().getId());
        pc.setCode(e.getProductCategory().getCode());
        pc.setName(e.getProductCategory().getName());
        pc.setIsActive(e.getProductCategory().getIsActive());
        r.setProductCategory(pc);
        r.setReferralName(e.getReferralName());
        r.setReferralCode(e.getReferralCode());
        r.setCampaignPartner(e.getCampaignPartner());
        r.setSalesId(e.getSalesId());
        r.setPicEmail(e.getPicEmail());
        r.setDescription(e.getDescription());
        r.setTotalConversion(e.getTotalConversion());
        r.setStatus(e.getStatus());
        r.setIsActive(e.getIsActive());
        return r;
    }
}
