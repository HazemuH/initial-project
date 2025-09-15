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
@Table(name = "product_variant_steps")
public class ProductVariantStep extends BaseSequencedEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "description")
    private String description;

    @Column(name = "logo_file_id")
    private String logoFileId;
}
