package com.bmi.bot.core.product.service.impl;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductVariantRequest;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.entity.ProductVariant;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.repository.ProductVariantRepository;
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
        v.setCode(request.getCode());
        v.setName(request.getName());
        v.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");
        v.setCoverImageFileId(request.getCoverImageFileId());
        v.setIsActive(request.getIsActive());
        if (request.getSequence() != null) {
            // Insert at specific position: shift up from that position
            variantRepository.shiftUpFrom(category.getId(), Math.max(0, request.getSequence()));
            v.setSequence(Math.max(0, request.getSequence()));
        } else {
            int maxSeq = variantRepository.maxSequenceByCategory(category.getId());
            v.setSequence(maxSeq + 1);
        }
        return toResponse(variantRepository.save(v));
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
        if (request.getCode() != null) v.setCode(request.getCode());
        if (request.getName() != null) v.setName(request.getName());
        if (request.getStatus() != null) v.setStatus(request.getStatus());
        v.setCoverImageFileId(request.getCoverImageFileId());
        if (request.getIsActive() != null) v.setIsActive(request.getIsActive());
        if (request.getSequence() != null) {
            int newPos = Math.max(0, request.getSequence());
            int current = v.getSequence();
            String catId = v.getProductCategory().getId();
            if (newPos != current) {
                variantRepository.moveWithinCategoryOneShot(catId, v.getId(), current, newPos);
                v.setSequence(newPos);
            }
        } else if (categoryChanged) {
            int maxSeq = variantRepository.maxSequenceByCategory(v.getProductCategory().getId());
            v.setSequence(maxSeq + 1);
        }
        return toResponse(variantRepository.save(v));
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
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setStatus(e.getStatus());
        r.setCoverImageFileId(e.getCoverImageFileId());
        r.setIsActive(e.getIsActive());
        r.setSequence(e.getSequence());
        return r;
    }
}
