package com.bmi.bot.core.product.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "product_variant_fee_details")
public class ProductVariantFeeDetail extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_id", nullable = false)
    private ProductVariantFee fee;

    @Column(name = "year_number", nullable = false)
    private Integer yearNumber;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "note_html")
    private String noteHtml;
}


