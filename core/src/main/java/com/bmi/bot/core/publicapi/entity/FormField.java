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
@Table(name = "form_fields")
public class FormField extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schema_id", nullable = false)
    private FormSchema schema;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private FormStep step;

    @Column(name = "key", nullable = false, length = 256)
    private String key;

    @Column(name = "label", nullable = false, length = 256)
    private String label;

    @Column(name = "type", nullable = false, length = 32)
    private String type;

    @Column(name = "required", nullable = false)
    private Boolean required = Boolean.FALSE;

    @Column(name = "field_order", nullable = false)
    private Integer order = 0;

    @Column(name = "admin_editable", nullable = false)
    private Boolean adminEditable = Boolean.FALSE;

    @Column(name = "revisable_by_customer", nullable = false)
    private Boolean revisableByCustomer = Boolean.TRUE;

    @Column(name = "sensitive", nullable = false)
    private Boolean sensitive = Boolean.FALSE;

    @Column(name = "mask", length = 16)
    private String mask;

    @Column(name = "default_value", length = 512)
    private String defaultValue;

    @Column(name = "widget", length = 32)
    private String widget;

    @Column(name = "placeholder", length = 256)
    private String placeholder;
}


