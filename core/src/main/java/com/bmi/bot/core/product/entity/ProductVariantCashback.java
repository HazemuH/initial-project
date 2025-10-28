package com.bmi.bot.core.product.entity;

import com.bmi.common.base.entity.BaseSequencedEntity;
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
@Table(name = "product_variant_cashbacks")
public class ProductVariantCashback extends BaseSequencedEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "logo_file_id")
    private String logoFileId;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "description_html")
    private String descriptionHtml;
}


