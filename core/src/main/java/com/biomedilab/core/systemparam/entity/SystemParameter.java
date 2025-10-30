package com.biomedilab.core.systemparam.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "system_parameters")
public class SystemParameter extends BaseEntity {

    @Column(name = "param_key", nullable = false, length = 150, unique = true)
    private String key;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private SystemParamType type;

    @Column(name = "value", nullable = false, columnDefinition = "TEXT")
    private String value;

    @Column(name = "description")
    private String description;

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;
}


