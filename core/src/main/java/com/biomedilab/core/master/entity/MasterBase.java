package com.biomedilab.core.master.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class MasterBase extends BaseEntity {

    @Column(name = "code", nullable = false, length = 64, unique = true)
    private String code;

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Column(name = "sequence", nullable = false)
    private Integer sequence = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;
}


