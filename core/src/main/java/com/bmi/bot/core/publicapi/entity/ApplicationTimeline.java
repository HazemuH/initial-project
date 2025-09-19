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

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "application_timeline")
public class ApplicationTimeline extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private CustomerApplication application;

    @Column(name = "step_key", nullable = false, length = 64)
    private String stepKey;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "message", length = 1024)
    private String message;

    @Column(name = "checked_at")
    private OffsetDateTime checkedAt;
}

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

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "application_timeline")
public class ApplicationTimeline extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private CustomerApplication application;

    @Column(name = "step_key", nullable = false, length = 64)
    private String stepKey;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "message", length = 1024)
    private String message;

    @Column(name = "checked_at")
    private OffsetDateTime checkedAt;
}


