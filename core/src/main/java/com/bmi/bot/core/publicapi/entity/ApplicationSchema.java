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
@Table(name = "application_schemas")
public class ApplicationSchema extends BaseEntity {
    @Column(name = "category_code", nullable = false, length = 32)
    private String categoryCode;

    @Column(name = "variant_code", length = 64)
    private String variantCode;

    @Column(name = "version", nullable = false, length = 64)
    private String version;

    @Column(name = "config_version", nullable = false, length = 64)
    private String configVersion;

    @Column(name = "schema_json", nullable = false, columnDefinition = "text")
    private String schemaJson;

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;
}


