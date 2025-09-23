package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.product.entity.ProductEligibilityStep;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.repository.ProductEligibilityConfigRepository;
import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse.Category;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse.StepOutline;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicMastersResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;
import com.bmi.bot.core.publicapi.entity.FormField;
import com.bmi.bot.core.publicapi.entity.FormSchema;
import com.bmi.bot.core.publicapi.entity.FormStep;
import com.bmi.bot.core.publicapi.repository.FormFieldRepository;
import com.bmi.bot.core.publicapi.repository.FormSchemaRepository;
import com.bmi.bot.core.publicapi.repository.FormStepRepository;
import com.bmi.bot.core.publicapi.service.PublicApplicationService;
import com.bmi.bot.core.publicapi.service.PublicFileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublicApplicationServiceImpl implements PublicApplicationService {

    private final FormSchemaRepository formSchemaRepository;
    private final FormStepRepository formStepRepository;
    private final FormFieldRepository formFieldRepository;
    private final com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository customerApplicationRepository;
    private final com.bmi.bot.core.publicapi.repository.ApplicationTimelineRepository applicationTimelineRepository;
    private final com.bmi.bot.core.publicapi.repository.RevisionRequestRepository revisionRequestRepository;
    private final com.bmi.bot.core.publicapi.repository.RevisionItemRepository revisionItemRepository;
    private final PublicFileStorageService publicFileStorageService;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductEligibilityConfigRepository productEligibilityConfigRepository;

    @Override
    public PublicBootstrapResponse bootstrap(String categoryCode) {
        FormSchema schema = formSchemaRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByCreatedAtDesc(categoryCode)
                .orElse(null);
        PublicBootstrapResponse res = new PublicBootstrapResponse();
        // Populate product/category from product tables by path variable (e.g., PL)
        productCategoryRepository.findByCode(categoryCode.toUpperCase()).ifPresent(cat -> {
            PublicBootstrapResponse.ProductInfo info = new PublicBootstrapResponse.ProductInfo();
            Category catDto = new Category();
            catDto.setCode(cat.getCode());
            catDto.setName(cat.getName());
            // Try to enrich with eligibility config
            productEligibilityConfigRepository.findByProductCategory_Id(cat.getId()).ifPresent(cfg -> {
                catDto.setTncHtml(cfg.getTermsAndConditions());
                catDto.setInstructionHtml(cfg.getInfoBoxDescription());
                if (cfg.getSteps() != null && !cfg.getSteps().isEmpty()) {
                    List<StepOutline> outlines = cfg.getSteps().stream()
                            .sorted(Comparator.comparing(ProductEligibilityStep::getStepNumber))
                            .map(s -> {
                                StepOutline o = new StepOutline();
                                o.setStepNumber(s.getStepNumber());
                                o.setDescription(s.getDescription());
                                return o;
                            })
                            .collect(Collectors.toList());
                    catDto.setSteps(outlines);
                }
            });
            info.setCategory(catDto);
            res.setProduct(info);
        });
        if (schema != null) {
            res.setConfigVersion(schema.getConfigVersion());
            PublicBootstrapResponse.Schema s = new PublicBootstrapResponse.Schema();
            List<FormStep> steps = formStepRepository.findBySchemaOrderByOrderAsc(schema);
            s.setSteps(steps.stream().map(st -> {
                PublicBootstrapResponse.SchemaStep dto = new PublicBootstrapResponse.SchemaStep();
                dto.setKey(st.getKey());
                dto.setTitle(st.getTitle());
                dto.setOrder(st.getOrder());
                return dto;
            }).collect(Collectors.toList()));
            List<FormField> fields = formFieldRepository.findBySchemaOrderByOrderAsc(schema);
            s.setFields(fields.stream().map(f -> {
                PublicBootstrapResponse.SchemaField dto = new PublicBootstrapResponse.SchemaField();
                dto.setKey(f.getKey());
                dto.setStepKey(f.getStep().getKey());
                dto.setLabel(f.getLabel());
                dto.setType(f.getType());
                dto.setRequired(Boolean.TRUE.equals(f.getRequired()));
                dto.setOrder(f.getOrder());
                dto.setAdminEditable(Boolean.TRUE.equals(f.getAdminEditable()));
                dto.setRevisableByCustomer(Boolean.TRUE.equals(f.getRevisableByCustomer()));
                dto.setSensitivity(Map.of("sensitive", Boolean.TRUE.equals(f.getSensitive())));
                Map<String, Object> ui = new HashMap<>();
                if (f.getWidget() != null) {
                    ui.put("widget", f.getWidget());
                }
                if (f.getPlaceholder() != null) {
                    ui.put("placeholder", f.getPlaceholder());
                }
                dto.setUi(ui);
                return dto;
            }).collect(Collectors.toList()));
            res.setSchema(s);
        } else {
            res.setConfigVersion(categoryCode.toLowerCase() + "-bootstrap-0");
        }
        // Upload + masters placeholders
        PublicBootstrapResponse.UploadSection upl = new PublicBootstrapResponse.UploadSection();
        upl.setRequired(List.of("ID_CARD_PHOTO","SELFIE_WITH_ID","BANK_STATEMENT","SIGNATURE"));
        upl.setOptional(List.of("NPWP","PAYSLIP"));
        upl.setConstraints(new HashMap<>());
        res.setUpload(upl);
        res.setMasters(Map.of());
        PublicBootstrapResponse.Flags flags = new PublicBootstrapResponse.Flags();
        flags.setEmailOtpEnabled(false);
        res.setFlags(flags);
        return res;
    }

    @Override
    public PublicCoverageResponse coverage(String categoryCode, String postal) {
        PublicCoverageResponse r = new PublicCoverageResponse();
        r.setCovered(true);
        r.setAreaName("Area " + postal);
        return r;
    }

    @Override
    public PublicMastersResponse masters(String categoryCode, String keys) {
        PublicMastersResponse m = new PublicMastersResponse();
        m.setData(Map.of());
        return m;
    }

    @Override
    public PublicApplicationSubmitResponse submit(String categoryCode, PublicApplicationSubmitRequest request) {
        String appNo = categoryCode + "-" + UUID.randomUUID();
        // Persist application minimal
        com.bmi.bot.core.publicapi.entity.CustomerApplication app = new com.bmi.bot.core.publicapi.entity.CustomerApplication();
        app.setApplicationNo(appNo);
        app.setCategoryCode(categoryCode);
        app.setStatus("IN_REVIEW");
        app.setPayloadJson("{}");
        customerApplicationRepository.save(app);
        return new PublicApplicationSubmitResponse(appNo, OffsetDateTime.now().toString());
    }

    @Override
    public PublicApplicationStatusResponse status(String categoryCode, String applicationNo) {
        var s = new PublicApplicationStatusResponse();
        var app = customerApplicationRepository.findByApplicationNo(applicationNo).orElse(null);
        s.setStatus(app != null ? app.getStatus() : "NOT_FOUND");
        s.setLastUpdateUtc(OffsetDateTime.now().toString());
        return s;
    }

    @Override
    public PublicApplicationStatusResponse.RevisionInfo getRevision(String categoryCode, String applicationNo) {
        return null;
    }

    @Override
    public boolean submitRevision(String categoryCode, String applicationNo, PublicRevisionRequest request) {
        var app = customerApplicationRepository.findByApplicationNo(applicationNo).orElse(null);
        if (app == null) return false;
        // Persist a revision request header if needed; here we just acknowledge
        return true;
    }

    @Override
    public String storeFile(String categoryCode, String docType, org.springframework.web.multipart.MultipartFile file) {
        return publicFileStorageService.store(file, categoryCode, docType);
    }
}


