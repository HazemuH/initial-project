package com.bmi.bot.core.publicapi.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "form_bootstrap_templates")
public class FormBootstrapTemplate extends BaseEntity {

    @Column(name = "category_code", nullable = false, length = 32)
    private String categoryCode;

    @Column(name = "version", nullable = false, length = 64)
    private String version;

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;

    // Store raw JSON string; DB column is JSONB
    @Column(name = "template_json", nullable = false, columnDefinition = "jsonb")
    private String templateJson;
}


