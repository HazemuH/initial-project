package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.publicapi.dto.*;
import com.bmi.bot.core.publicapi.entity.FormField;
import com.bmi.bot.core.publicapi.entity.FormSchema;
import com.bmi.bot.core.publicapi.entity.FormStep;
import com.bmi.bot.core.publicapi.repository.FormFieldRepository;
import com.bmi.bot.core.publicapi.repository.FormSchemaRepository;
import com.bmi.bot.core.publicapi.repository.FormStepRepository;
import com.bmi.bot.core.publicapi.service.PublicApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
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

    @Override
    public PublicBootstrapResponse bootstrap(String categoryCode, String variantCode) {
        FormSchema schema = formSchemaRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByCreatedAtDesc(categoryCode)
                .orElse(null);
        PublicBootstrapResponse res = new PublicBootstrapResponse();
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
                dto.setUi(Map.of("widget", f.getWidget(), "placeholder", f.getPlaceholder()));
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
        return new PublicApplicationSubmitResponse(appNo, OffsetDateTime.now().toString());
    }

    @Override
    public PublicApplicationStatusResponse status(String categoryCode, String applicationNo) {
        PublicApplicationStatusResponse s = new PublicApplicationStatusResponse();
        s.setStatus("IN_REVIEW");
        s.setLastUpdateUtc(OffsetDateTime.now().toString());
        return s;
    }

    @Override
    public PublicApplicationStatusResponse.RevisionInfo getRevision(String categoryCode, String applicationNo) {
        return null;
    }

    @Override
    public boolean submitRevision(String categoryCode, String applicationNo, PublicRevisionRequest request) {
        return true;
    }
}


