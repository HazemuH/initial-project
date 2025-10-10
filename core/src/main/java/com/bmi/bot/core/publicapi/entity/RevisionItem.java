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
@Table(name = "revision_items")
public class RevisionItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revision_id", nullable = false)
    private RevisionRequest revision;

    @Column(name = "kind", nullable = false, length = 8)
    private String kind; // FIELD|DOC

    @Column(name = "item_key", nullable = false, length = 256)
    private String key;

    @Column(name = "reason", length = 512)
    private String reason;

    @Column(name = "required", nullable = false)
    private Boolean required = Boolean.TRUE;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "PENDING";
}


