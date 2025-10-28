package com.bmi.bot.core.product.service.impl;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductConfigRequest;
import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.bot.core.product.dto.ProductStepDto;
import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.entity.ProductEligibilityConfig;
import com.bmi.bot.core.product.entity.ProductEligibilityStep;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.repository.ProductEligibilityConfigRepository;
import com.bmi.bot.core.product.repository.ProductEligibilityStepRepository;
import com.bmi.bot.core.product.service.ProductService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

	private final ProductCategoryRepository productCategoryRepository;
    private final ProductEligibilityConfigRepository configRepository;
    private final ProductEligibilityStepRepository stepRepository;
	private final EntitySpecificationBuilder<ProductCategory> productCategorySpecificationBuilder;

	@Override
	public Page<ProductCategoryResponse> listCategories(Criteria criteria, Pageable pageable) {
		Page<ProductCategory> page = productCategoryRepository.findAll(criteria.toSpecification(productCategorySpecificationBuilder), pageable);
		return page.map(this::toCategoryResponse);
	}

	@Override
	public ProductConfigResponse getEligibilityConfig(String productCategoryId) {
		return configRepository.findByProductCategory_Id(productCategoryId)
			.map(this::toConfigResponse)
			.orElseGet(() -> {
				ProductCategory category = productCategoryRepository.findById(productCategoryId)
					.orElseThrow(() -> new IllegalArgumentException("Product category not found: " + productCategoryId));
				ProductEligibilityConfig placeholder = new ProductEligibilityConfig();
				placeholder.setProductCategory(category);
				placeholder.setStatus("INACTIVE");
				placeholder.setInfoBoxEnabled(Boolean.FALSE);
				placeholder.setTermsAndConditions(null);
				placeholder.setInfoBoxDescription(null);
				placeholder.setSteps(new java.util.ArrayList<>());
				return toConfigResponse(placeholder);
			});
	}

	@Override
	@Transactional
	public ProductConfigResponse upsertEligibilityConfig(String productCategoryId, ProductConfigRequest request) {
		ProductCategory category = productCategoryRepository.findById(productCategoryId)
			.orElseThrow(() -> new IllegalArgumentException("Product category not found: " + productCategoryId));
		// Optional: update category name when provided
		if (request.getProductCategoryName() != null && !request.getProductCategoryName().isBlank()) {
			category.setName(request.getProductCategoryName().trim());
		}
        ProductEligibilityConfig config = configRepository.findByProductCategory_Id(productCategoryId)
            .orElseGet(ProductEligibilityConfig::new);
		config.setProductCategory(category);
		config.setStatus(Boolean.TRUE.equals(request.getActive()) ? "ACTIVE" : "INACTIVE");
		config.setTermsAndConditions(request.getTermsAndConditions());
		config.setInfoBoxEnabled(Boolean.TRUE.equals(request.getInfoBoxEnabled()));
		config.setInfoBoxDescription(request.getInfoBoxDescription());
        config.setIntroTitle(request.getIntroTitle());
        config.setIntroDescription(request.getIntroDescription());
        config.setNoticeTitle(request.getNoticeTitle());

        // Replace all steps atomically: delete existing rows, then insert from request
        if (config.getId() != null) {
            stepRepository.deleteByConfigId(config.getId());
            config.getSteps().clear();
        }
		List<ProductEligibilityStep> steps = new ArrayList<>();
		for (ProductStepDto dto : request.getSteps()) {
			ProductEligibilityStep step = new ProductEligibilityStep();
			step.setConfig(config);
			// Keep sequence aligned with stepNumber to satisfy BaseSequencedEntity validation
			step.setSequence(dto.getStepNumber());
			step.setStepNumber(dto.getStepNumber());
			step.setDescription(dto.getDescription());
			step.setLogoFileId(dto.getLogoFileId());
			steps.add(step);
		}
		config.getSteps().addAll(steps);

        ProductEligibilityConfig saved = configRepository.save(config);
		return toConfigResponse(saved);
	}

	private ProductCategoryResponse toCategoryResponse(ProductCategory entity) {
		ProductCategoryResponse r = new ProductCategoryResponse();
		r.setId(entity.getId());
		r.setCode(entity.getCode());
		r.setName(entity.getName());
		r.setIsActive(entity.getIsActive());
		return r;
	}

	private ProductConfigResponse toConfigResponse(ProductEligibilityConfig entity) {
		ProductConfigResponse r = new ProductConfigResponse();
		r.setId(entity.getId());
		// map embedded category summary
		ProductCategoryResponse category = new ProductCategoryResponse();
		category.setId(entity.getProductCategory().getId());
		category.setCode(entity.getProductCategory().getCode());
		category.setName(entity.getProductCategory().getName());
		category.setIsActive(entity.getProductCategory().getIsActive());
		r.setProductCategory(category);
		r.setStatus(entity.getStatus());
		r.setTermsAndConditions(entity.getTermsAndConditions());
		r.setInfoBoxEnabled(entity.getInfoBoxEnabled());
		r.setInfoBoxDescription(entity.getInfoBoxDescription());
        r.setIntroTitle(entity.getIntroTitle());
        r.setIntroDescription(entity.getIntroDescription());
        r.setNoticeTitle(entity.getNoticeTitle());
		List<ProductStepDto> steps = entity.getSteps().stream()
			.sorted(Comparator.comparing(ProductEligibilityStep::getStepNumber))
			.map(s -> {
				ProductStepDto d = new ProductStepDto();
				d.setStepNumber(s.getStepNumber());
				d.setDescription(s.getDescription());
				d.setLogoFileId(s.getLogoFileId());
				return d;
			}).toList();
		r.setSteps(steps);
		r.setCreatedAt(entity.getCreatedAt());
		r.setUpdatedAt(entity.getUpdatedAt());
		return r;
	}
}
