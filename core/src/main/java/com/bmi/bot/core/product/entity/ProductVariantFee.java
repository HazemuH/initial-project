package com.bmi.bot.core.product.entity;

import com.bmi.common.base.entity.BaseEntity;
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
@Table(name = "product_variant_fees")
public class ProductVariantFee extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "wizard_enabled", nullable = false)
    private Boolean wizardEnabled = Boolean.FALSE;

    @Column(name = "total_years")
    private Integer totalYears;

    @Column(name = "logo_file_id")
    private String logoFileId;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "description_html")
    private String descriptionHtml;

    @OneToMany(mappedBy = "fee", orphanRemoval = true)
    private List<ProductVariantFeeDetail> details = new ArrayList<>();
}


