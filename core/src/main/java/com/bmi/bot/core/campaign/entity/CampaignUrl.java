package com.bmi.bot.core.campaign.entity;

import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "campaign_urls")
public class CampaignUrl extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_id", nullable = false)
    private ProductCategory productCategory;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "utm_source", nullable = false, length = 64)
    private String utmSource;

    @Column(name = "utm_medium", nullable = false, length = 64)
    private String utmMedium;

    @Column(name = "utm_campaign", nullable = false, length = 128)
    private String utmCampaign;

    @Column(name = "utm_content", length = 128)
    private String utmContent;

    @Column(name = "utm_term", length = 128)
    private String utmTerm;

    @Column(name = "base_url", nullable = false, length = 512)
    private String baseUrl;

    @Column(name = "generated_url", length = 1024)
    private String generatedUrl;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "total_conversion", nullable = false)
    private Integer totalConversion = 0;

    @Column(name = "status", nullable = false, length = 16)
    private String status = "ACTIVE";

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;
}
