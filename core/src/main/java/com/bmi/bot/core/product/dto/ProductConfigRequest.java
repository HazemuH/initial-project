package com.bmi.bot.core.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProductConfigRequest {
    @NotNull
    private Boolean active;
    private String termsAndConditions;
    private Boolean infoBoxEnabled;
    private String infoBoxDescription;
    private String introTitle;
    private String introDescription;
    private String noticeTitle;
    @Size(max = 128)
    private String productCategoryName; // optional: update category name
    @NotNull
    private List<ProductStepDto> steps;
}
