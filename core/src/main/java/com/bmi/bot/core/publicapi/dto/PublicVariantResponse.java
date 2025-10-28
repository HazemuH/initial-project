package com.bmi.bot.core.publicapi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PublicVariantResponse {
    private String id;
    private Category category;
    private String name;
    private String status;
    private Boolean isActive;
    private Integer sequence;
    private String coverImagePreviewUrl;
    private List<Benefit> benefits;
    private List<Cashback> cashbacks;
    private List<String> cashbackNotes; // text blocks
    private Fee fee;

    @Data
    public static class Category {
        private String id;
        private String code;
        private String name;
    }

    @Data
    public static class Benefit {
        private Integer sequence;
        private String title;
        private String descriptionHtml;
        private String logoPreviewUrl;
    }

    @Data
    public static class Cashback {
        private Integer sequence;
        private String title;
        private String descriptionHtml;
        private String logoPreviewUrl;
    }

    @Data
    public static class Fee {
        private Boolean wizardEnabled;
        private Integer totalYears;
        private String title;
        private String descriptionHtml;
        private String logoPreviewUrl;
        private List<FeeDetail> details;
    }

    @Data
    public static class FeeDetail {
        private Integer yearNumber;
        private BigDecimal amount;
        private String noteHtml;
    }
}


