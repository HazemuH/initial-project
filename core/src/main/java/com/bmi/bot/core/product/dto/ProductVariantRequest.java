package com.bmi.bot.core.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductVariantRequest {
    @NotBlank
    private String productCategoryId;

    @NotBlank
    @Size(max = 128)
    private String name;

    @Size(max = 16)
    private String status; // ACTIVE/INACTIVE

    private String coverImageFileId; // optional fileId

    @NotNull
    private Boolean isActive;

    private Integer sequence; // optional; default 0

    // FE sections
    private List<BenefitDto> benefits;
    private List<CashbackDto> cashbacks;
    private List<String> cashbackNotes; // ordered HTML blocks
    private FeeDto fee; // optional
    private TermsDto terms; // optional

    @Data
    public static class BenefitDto {
        private Integer sequence;
        private String logoFileId;
        private String title;
        private String descriptionHtml;
    }

    @Data
    public static class CashbackDto {
        private Integer sequence;
        private String logoFileId;
        private String title;
        private String descriptionHtml;
    }

    @Data
    public static class FeeDto {
        private Boolean wizardEnabled;
        private Integer totalYears;
        private String logoFileId;
        private String title;
        private String descriptionHtml;
        private List<FeeDetailDto> details;
    }

    @Data
    public static class FeeDetailDto {
        private Integer yearNumber;
        private BigDecimal amount;
        private String noteHtml;
    }

    @Data
    public static class TermsDto {
        private String tncGeneralHtml;
        private String tncDocumentRequirementsHtml;
    }
}


