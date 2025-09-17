package com.bmi.bot.core.referral.entity;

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

@Getter
@Setter
@Entity
@Table(name = "referrals")
public class Referral extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_id", nullable = false)
    private ProductCategory productCategory;

    @Column(name = "referral_name", nullable = false, length = 128)
    private String referralName;

    @Column(name = "referral_code", nullable = false, length = 64)
    private String referralCode;

    @Column(name = "campaign_partner", nullable = false, length = 128)
    private String campaignPartner;

    @Column(name = "sales_id", length = 64)
    private String salesId;

    @Column(name = "pic_email", length = 128)
    private String picEmail;

    @Column(name = "description")
    private String description;

    @Column(name = "total_conversion", nullable = false)
    private Integer totalConversion = 0;

    @Column(name = "status", nullable = false, length = 16)
    private String status = "ACTIVE";

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;
}
