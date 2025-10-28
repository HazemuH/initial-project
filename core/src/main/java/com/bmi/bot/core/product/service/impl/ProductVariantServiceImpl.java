package com.bmi.bot.core.product.service.impl;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductVariantRequest;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.entity.ProductVariant;
import com.bmi.bot.core.product.entity.ProductVariantBenefit;
import com.bmi.bot.core.product.entity.ProductVariantCashback;
import com.bmi.bot.core.product.entity.ProductVariantCashbackNote;
import com.bmi.bot.core.product.entity.ProductVariantFee;
import com.bmi.bot.core.product.entity.ProductVariantFeeDetail;
import com.bmi.bot.core.product.entity.ProductVariantTerms;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.repository.ProductVariantBenefitRepository;
import com.bmi.bot.core.product.repository.ProductVariantCashbackNoteRepository;
import com.bmi.bot.core.product.repository.ProductVariantCashbackRepository;
import com.bmi.bot.core.product.repository.ProductVariantFeeDetailRepository;
import com.bmi.bot.core.product.repository.ProductVariantFeeRepository;
import com.bmi.bot.core.product.repository.ProductVariantRepository;
import com.bmi.bot.core.product.repository.ProductVariantTermsRepository;
import com.bmi.bot.core.product.service.ProductVariantService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductVariantServiceImpl implements ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductCategoryRepository categoryRepository;
    private final ProductVariantBenefitRepository benefitRepository;
    private final ProductVariantCashbackRepository cashbackRepository;
    private final ProductVariantCashbackNoteRepository cashbackNoteRepository;
    private final ProductVariantFeeRepository feeRepository;
    private final ProductVariantFeeDetailRepository feeDetailRepository;
    private final ProductVariantTermsRepository termsRepository;
    private final EntitySpecificationBuilder<ProductVariant> variantSpecificationBuilder;

    @Override
    public Page<ProductVariantResponse> list(Criteria criteria, Pageable pageable) {
        return variantRepository.findAll(criteria.toSpecification(variantSpecificationBuilder), pageable)
            .map(this::toResponse);
    }

    @Override
    public ProductVariantResponse getById(String id) {
        return variantRepository.findById(id).map(this::toResponse).orElse(null);
    }

    @Override
    @Transactional
    public ProductVariantResponse create(ProductVariantRequest request) {
        ProductCategory category = categoryRepository.findById(request.getProductCategoryId())
            .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + request.getProductCategoryId()));
        ProductVariant v = new ProductVariant();
        v.setProductCategory(category);
        v.setName(request.getName());
        v.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");
        v.setCoverImageFileId(request.getCoverImageFileId());
        v.setIsActive(request.getIsActive());
        if (request.getSequence() != null) {
            int newPos = Math.max(0, request.getSequence());
            java.util.List<ProductVariant> toShift = variantRepository
                .findByProductCategory_IdAndSequenceGreaterThanEqualOrderBySequenceAsc(category.getId(), newPos);
            for (ProductVariant pv : toShift) {
                pv.setSequence(pv.getSequence() + 1);
            }
            v.setSequence(newPos);
            // Save shifted later along with new variant
            variantRepository.saveAll(toShift);
        } else {
            ProductVariant last = variantRepository.findTopByProductCategory_IdOrderBySequenceDesc(category.getId());
            int maxSeq = last != null ? last.getSequence() : -1;
            v.setSequence(maxSeq + 1);
        }
        ProductVariant saved = variantRepository.save(v);
        upsertVariantSections(saved, request);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProductVariantResponse update(String id, ProductVariantRequest request) {
        ProductVariant v = variantRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product variant not found: " + id));
        boolean categoryChanged = false;
        if (request.getProductCategoryId() != null && !request.getProductCategoryId().equals(v.getProductCategory().getId())) {
            ProductCategory category = categoryRepository.findById(request.getProductCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + request.getProductCategoryId()));
            v.setProductCategory(category);
            categoryChanged = true;
        }
        if (request.getName() != null) v.setName(request.getName());
        if (request.getStatus() != null) v.setStatus(request.getStatus());
        v.setCoverImageFileId(request.getCoverImageFileId());
        if (request.getIsActive() != null) v.setIsActive(request.getIsActive());
        if (request.getSequence() != null) {
            int newPos = Math.max(0, request.getSequence());
            int current = v.getSequence();
            String catId = v.getProductCategory().getId();
            if (newPos != current) {
                if (newPos < current) {
                    java.util.List<ProductVariant> range = variantRepository
                        .findByProductCategory_IdAndSequenceBetweenOrderBySequenceAsc(catId, newPos, current - 1);
                    for (ProductVariant pv : range) {
                        pv.setSequence(pv.getSequence() + 1);
                    }
                    variantRepository.saveAll(range);
                } else {
                    java.util.List<ProductVariant> range = variantRepository
                        .findByProductCategory_IdAndSequenceBetweenOrderBySequenceAsc(catId, current + 1, newPos);
                    for (ProductVariant pv : range) {
                        pv.setSequence(pv.getSequence() - 1);
                    }
                    variantRepository.saveAll(range);
                }
                v.setSequence(newPos);
            }
        } else if (categoryChanged) {
            ProductVariant last = variantRepository.findTopByProductCategory_IdOrderBySequenceDesc(v.getProductCategory().getId());
            int maxSeq = last != null ? last.getSequence() : -1;
            v.setSequence(maxSeq + 1);
        }
        ProductVariant saved = variantRepository.save(v);
        upsertVariantSections(saved, request);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        variantRepository.deleteById(id);
    }

    private ProductVariantResponse toResponse(ProductVariant e) {
        ProductVariantResponse r = new ProductVariantResponse();
        r.setId(e.getId());
        ProductCategoryResponse pc = new ProductCategoryResponse();
        pc.setId(e.getProductCategory().getId());
        pc.setCode(e.getProductCategory().getCode());
        pc.setName(e.getProductCategory().getName());
        pc.setIsActive(e.getProductCategory().getIsActive());
        r.setProductCategory(pc);
        r.setName(e.getName());
        r.setStatus(e.getStatus());
        r.setCoverImageFileId(e.getCoverImageFileId());
        r.setIsActive(e.getIsActive());
        r.setSequence(e.getSequence());
        // Benefits
        java.util.List<ProductVariantResponse.BenefitDto> benefits = benefitRepository.findAll(
            (root, q, cb) -> cb.equal(root.get("variant").get("id"), e.getId()))
            .stream()
            .sorted(java.util.Comparator.comparingInt(b -> b.getSequence() != null ? b.getSequence() : 0))
            .map(b -> {
                ProductVariantResponse.BenefitDto d = new ProductVariantResponse.BenefitDto();
                d.setSequence(b.getSequence());
                d.setLogoFileId(b.getLogoFileId());
                d.setTitle(b.getTitle());
                d.setDescriptionHtml(b.getDescriptionHtml());
                return d;
            }).toList();
        r.setBenefits(benefits);
        // Cashbacks
        java.util.List<ProductVariantResponse.CashbackDto> cashbacks = cashbackRepository.findAll(
            (root, q, cb) -> cb.equal(root.get("variant").get("id"), e.getId()))
            .stream()
            .sorted(java.util.Comparator.comparingInt(c -> c.getSequence() != null ? c.getSequence() : 0))
            .map(c -> {
                ProductVariantResponse.CashbackDto d = new ProductVariantResponse.CashbackDto();
                d.setSequence(c.getSequence());
                d.setLogoFileId(c.getLogoFileId());
                d.setTitle(c.getTitle());
                d.setDescriptionHtml(c.getDescriptionHtml());
                return d;
            }).toList();
        r.setCashbacks(cashbacks);
        java.util.List<String> notes = cashbackNoteRepository.findAll(
            (root, q, cb) -> cb.equal(root.get("variant").get("id"), e.getId()))
            .stream()
            .sorted(java.util.Comparator.comparingInt(n -> n.getSequence() != null ? n.getSequence() : 0))
            .map(ProductVariantCashbackNote::getTextHtml)
            .toList();
        r.setCashbackNotes(notes);
        // Fee (single row per variant)
        java.util.List<ProductVariantFee> fees = feeRepository.findAll((root, q, cb) -> cb.equal(root.get("variant").get("id"), e.getId()));
        if (!fees.isEmpty()) {
            ProductVariantFee fee = fees.get(0);
            ProductVariantResponse.FeeDto fd = new ProductVariantResponse.FeeDto();
            fd.setWizardEnabled(fee.getWizardEnabled());
            fd.setTotalYears(fee.getTotalYears());
            fd.setLogoFileId(fee.getLogoFileId());
            fd.setTitle(fee.getTitle());
            fd.setDescriptionHtml(fee.getDescriptionHtml());
            java.util.List<ProductVariantResponse.FeeDetailDto> details = feeDetailRepository.findAll(
                (root, q, cb) -> cb.equal(root.get("fee").get("id"), fee.getId()))
                .stream()
                .sorted(java.util.Comparator.comparingInt(ProductVariantFeeDetail::getYearNumber))
                .map(d -> {
                    ProductVariantResponse.FeeDetailDto rd = new ProductVariantResponse.FeeDetailDto();
                    rd.setYearNumber(d.getYearNumber());
                    rd.setAmount(d.getAmount());
                    rd.setNoteHtml(d.getNoteHtml());
                    return rd;
                }).toList();
            fd.setDetails(details);
            r.setFee(fd);
        }
        termsRepository.findByVariant_Id(e.getId()).ifPresent(t -> {
            ProductVariantResponse.TermsDto td = new ProductVariantResponse.TermsDto();
            td.setTncGeneralHtml(t.getTncGeneralHtml());
            td.setTncDocumentRequirementsHtml(t.getTncDocumentRequirementsHtml());
            r.setTerms(td);
        });
        return r;
    }

    private void upsertVariantSections(ProductVariant variant, ProductVariantRequest request) {
        // Replace all child rows per section
        String variantId = variant.getId();
        benefitRepository.deleteByVariant_Id(variantId);
        cashbackRepository.deleteByVariant_Id(variantId);
        cashbackNoteRepository.deleteByVariant_Id(variantId);
        feeDetailRepository.deleteByFee_Variant_Id(variantId);
        feeRepository.deleteByVariant_Id(variantId);
        // Ensure deletes are flushed before inserting to satisfy unique constraints
        feeDetailRepository.flush();
        feeRepository.flush();
        cashbackNoteRepository.flush();
        cashbackRepository.flush();
        benefitRepository.flush();

        if (request.getBenefits() != null) {
            java.util.Set<Integer> used = new java.util.HashSet<>();
            int nextSeq = 0;
            for (ProductVariantRequest.BenefitDto b : request.getBenefits()) {
                ProductVariantBenefit e = new ProductVariantBenefit();
                e.setVariant(variant);
                Integer desired = b.getSequence();
                int assigned;
                if (desired != null && desired >= 0 && !used.contains(desired)) {
                    assigned = desired;
                } else {
                    while (used.contains(nextSeq)) nextSeq++;
                    assigned = nextSeq++;
                }
                used.add(assigned);
                e.setSequence(assigned);
                e.setLogoFileId(b.getLogoFileId());
                e.setTitle(b.getTitle());
                e.setDescriptionHtml(b.getDescriptionHtml());
                benefitRepository.save(e);
            }
        }

        if (request.getCashbacks() != null) {
            java.util.Set<Integer> used = new java.util.HashSet<>();
            int nextSeq = 0;
            for (ProductVariantRequest.CashbackDto c : request.getCashbacks()) {
                ProductVariantCashback e = new ProductVariantCashback();
                e.setVariant(variant);
                Integer desired = c.getSequence();
                int assigned;
                if (desired != null && desired >= 0 && !used.contains(desired)) {
                    assigned = desired;
                } else {
                    while (used.contains(nextSeq)) nextSeq++;
                    assigned = nextSeq++;
                }
                used.add(assigned);
                e.setSequence(assigned);
                e.setLogoFileId(c.getLogoFileId());
                e.setTitle(c.getTitle());
                e.setDescriptionHtml(c.getDescriptionHtml());
                cashbackRepository.save(e);
            }
        }

        if (request.getCashbackNotes() != null) {
            int i = 0;
            for (String note : request.getCashbackNotes()) {
                ProductVariantCashbackNote n = new ProductVariantCashbackNote();
                n.setVariant(variant);
                n.setSequence(i++);
                n.setTextHtml(note);
                cashbackNoteRepository.save(n);
            }
        }

        if (request.getFee() != null) {
            ProductVariantRequest.FeeDto fd = request.getFee();
            ProductVariantFee fee = new ProductVariantFee();
            fee.setVariant(variant);
            fee.setWizardEnabled(Boolean.TRUE.equals(fd.getWizardEnabled()));
            fee.setTotalYears(fd.getTotalYears());
            fee.setLogoFileId(fd.getLogoFileId());
            fee.setTitle(fd.getTitle());
            fee.setDescriptionHtml(fd.getDescriptionHtml());
            ProductVariantFee savedFee = feeRepository.save(fee);
            if (fd.getDetails() != null) {
                java.util.Set<Integer> seenYears = new java.util.HashSet<>();
                for (ProductVariantRequest.FeeDetailDto d : fd.getDetails()) {
                    if (d.getYearNumber() == null || d.getYearNumber() < 1) continue; // skip invalid
                    if (!seenYears.add(d.getYearNumber())) continue; // skip duplicates
                    ProductVariantFeeDetail ed = new ProductVariantFeeDetail();
                    ed.setFee(savedFee);
                    ed.setYearNumber(d.getYearNumber());
                    ed.setAmount(d.getAmount());
                    ed.setNoteHtml(d.getNoteHtml());
                    feeDetailRepository.save(ed);
                }
            }
        }

        if (request.getTerms() != null) {
            ProductVariantTerms t = termsRepository.findByVariant_Id(variantId).orElseGet(ProductVariantTerms::new);
            t.setVariant(variant);
            t.setTncGeneralHtml(request.getTerms().getTncGeneralHtml());
            t.setTncDocumentRequirementsHtml(request.getTerms().getTncDocumentRequirementsHtml());
            termsRepository.save(t);
        } else {
            // if null, keep existing terms; FE can explicitly send empty to clear
        }
    }
}
