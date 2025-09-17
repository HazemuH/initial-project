package com.bmi.bot.core.product.dto;

import lombok.Data;

@Data
public class ProductCategoryResponse {
    private String id;
    private String code;
    private String name;
    private Boolean isActive;
}
