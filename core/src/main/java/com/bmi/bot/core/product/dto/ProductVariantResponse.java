package com.bmi.bot.core.product.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductVariantResponse {
    private String id;
    private ProductCategoryResponse productCategory;
    private String name;
    private String status;
    private String coverImageFileId;
    private Boolean isActive;
    private Integer sequence;

    private List<BenefitDto> benefits;
    private List<CashbackDto> cashbacks;
    private List<String> cashbackNotes;
    private FeeDto fee;
    private TermsDto terms;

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


