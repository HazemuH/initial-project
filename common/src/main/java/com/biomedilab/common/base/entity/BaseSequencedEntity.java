package com.biomedilab.common.base.entity;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseSequencedEntity extends BaseEntity {

    @Column(nullable = false)
    @Min(value = 1)
    @NotNull
    private Integer sequence;
}
