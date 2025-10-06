package com.bmi.bot.core.product.dto;

import lombok.Data;

@Data
public class ProductVariantResponse {
    private String id;
    private ProductCategoryResponse productCategory;
    private String code;
    private String name;
    private String status;
    private String coverImageFileId;
    private Boolean isActive;
    private Integer sequence;
}


