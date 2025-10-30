package com.biomedilab.core.master.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "master_zips")
public class GeoZip extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, length = 16, unique = true)
    private String code;

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Column(name = "covered", nullable = false)
    private Boolean covered = Boolean.TRUE;

    @Column(name = "sequence", nullable = false)
    private Integer sequence = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "village_code", length = 64)
    private String villageCode;
}




