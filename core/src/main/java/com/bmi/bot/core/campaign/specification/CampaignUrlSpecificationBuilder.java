package com.bmi.bot.core.campaign.specification;

import com.bmi.bot.core.campaign.entity.CampaignUrl;
import com.bmi.common.specification.annotation.QueryCriteria;
import com.bmi.common.specification.annotation.QueryCriterion;
import com.bmi.common.specification.annotation.QuerySpecificationBuilder;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.bmi.common.specification.operation.Operator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@QuerySpecificationBuilder
public interface CampaignUrlSpecificationBuilder extends EntitySpecificationBuilder<CampaignUrl> {

    @QueryCriteria({
        @QueryCriterion(key = "productCategoryId", value = "productCategory.id", operator = Operator.EQUAL),
        @QueryCriterion(key = "productCategoryCode", value = "productCategory.code", operator = Operator.EQUAL),
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "utmSource", operator = Operator.LIKE),
        @QueryCriterion(key = "utmMedium", operator = Operator.LIKE),
        @QueryCriterion(key = "utmCampaign", operator = Operator.LIKE),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<CampaignUrl> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}
