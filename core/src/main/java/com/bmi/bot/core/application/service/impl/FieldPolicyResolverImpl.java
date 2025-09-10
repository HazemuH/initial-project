package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.FieldClassification;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.repository.FieldClassificationRepository;
import com.bmi.bot.core.application.repository.FieldMasterRepository;
import com.bmi.bot.core.application.service.FieldPolicyResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FieldPolicyResolverImpl implements FieldPolicyResolver {

    private final FieldMasterRepository fieldMasterRepository;
    private final FieldClassificationRepository fieldClassificationRepository;

    @Override
    public Map<String, EffectiveFieldPolicy> resolvePoliciesByProduct(String productId) {
        List<FieldMaster> fields = fieldMasterRepository.findByProductIdOrderByCustomerStepNumberAscCustomerDisplayOrderAsc(productId);
        Map<String, EffectiveFieldPolicy> result = new HashMap<>();

        // Base from FieldMaster
        for (FieldMaster f : fields) {
            result.put(f.getId(), new EffectiveFieldPolicy(
                Boolean.TRUE.equals(f.getIsSensitiveData()),
                Boolean.TRUE.equals(f.getAdminCanRevise()),
                Boolean.TRUE.equals(f.getCustomerRevisionRequired())
            ));
        }

        // Overrides from FieldClassification
        List<FieldClassification> overrides = fieldClassificationRepository.findAll();
        for (FieldClassification fc : overrides) {
            if (fc.getFieldMaster() != null && fc.getProduct() != null && productId.equals(fc.getProduct().getId())) {
                String fid = fc.getFieldMaster().getId();
                EffectiveFieldPolicy base = result.get(fid);
                if (base != null) {
                    result.put(fid, new EffectiveFieldPolicy(
                        Boolean.TRUE.equals(fc.getSensitive()),
                        base.adminCanRevise(),
                        base.customerRevisionRequired()
                    ));
                }
            }
        }

        return result;
    }
}


