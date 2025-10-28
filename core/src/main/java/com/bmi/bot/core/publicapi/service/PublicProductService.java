package com.bmi.bot.core.publicapi.service;

import com.bmi.bot.core.product.dto.ProductConfigResponse;

public interface PublicProductService {

    ProductConfigResponse getEligibilityConfigByCategoryCode(String categoryCode);

    String getCategoryIdByCode(String categoryCode);
}


