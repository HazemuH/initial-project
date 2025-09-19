package com.bmi.bot.core.publicapi.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.*;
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


