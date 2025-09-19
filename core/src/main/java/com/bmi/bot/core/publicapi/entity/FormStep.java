package com.bmi.bot.core.publicapi.entity;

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
@Table(name = "form_steps")
public class FormStep extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schema_id", nullable = false)
    private FormSchema schema;

    @Column(name = "key", nullable = false, length = 64)
    private String key;

    @Column(name = "title", nullable = false, length = 128)
    private String title;

    @Column(name = "step_order", nullable = false)
    private Integer order;
}


