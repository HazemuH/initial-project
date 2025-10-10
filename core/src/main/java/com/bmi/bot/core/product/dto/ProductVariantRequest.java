package com.bmi.bot.core.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductVariantRequest {
    @NotBlank
    private String productCategoryId;

    @NotBlank
    @Size(max = 64)
    private String code;

    @NotBlank
    @Size(max = 128)
    private String name;

    @Size(max = 16)
    private String status; // ACTIVE/INACTIVE

    private String coverImageFileId; // optional fileId

    @NotNull
    private Boolean isActive;

    private Integer sequence; // optional; default 0
}


