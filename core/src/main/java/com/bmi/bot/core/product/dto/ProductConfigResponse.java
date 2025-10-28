package com.bmi.bot.core.product.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductConfigResponse {
    private String id;
    private ProductCategoryResponse productCategory;
    private String status;
    private String termsAndConditions;
    private Boolean infoBoxEnabled;
    private String infoBoxDescription;
    private String introTitle;
    private String introDescription;
    private String noticeTitle;
    private List<ProductStepDto> steps;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
