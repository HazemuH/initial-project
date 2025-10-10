package com.bmi.bot.core.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ProductVariantReorderRequest {
    @NotBlank
    private String productCategoryId;

    @NotEmpty
    private List<String> orderedVariantIds;
}


