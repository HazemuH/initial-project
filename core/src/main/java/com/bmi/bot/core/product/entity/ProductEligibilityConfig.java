package com.bmi.bot.core.product.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "product_eligibility_configs")
public class ProductEligibilityConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_id", nullable = false)
    private ProductCategory productCategory;

    @Column(name = "status", nullable = false, length = 16)
    private String status = "ACTIVE";

    @Column(name = "terms_and_conditions")
    private String termsAndConditions;

    @Column(name = "info_box_enabled", nullable = false)
    private Boolean infoBoxEnabled = Boolean.FALSE;

    @Column(name = "info_box_description")
    private String infoBoxDescription;

    @Column(name = "intro_title", length = 200)
    private String introTitle;

    @Column(name = "intro_description")
    private String introDescription;

    @Column(name = "notice_title", length = 300)
    private String noticeTitle;

    @OneToMany(mappedBy = "config", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ProductEligibilityStep> steps = new ArrayList<>();
}
