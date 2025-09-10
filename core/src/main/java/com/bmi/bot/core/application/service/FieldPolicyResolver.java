package com.bmi.bot.core.application.service;

import java.util.Map;

public interface FieldPolicyResolver {
    /**
     * Merge policy from FieldMaster and FieldClassification for a product
     * @return map fieldMasterId -> effective policy
     */
    Map<String, EffectiveFieldPolicy> resolvePoliciesByProduct(String productId);

    /**
     * Effective policy for a single field
     */
    record EffectiveFieldPolicy(
        boolean sensitive,
        boolean adminCanRevise,
        boolean customerRevisionRequired
    ) { }
}


