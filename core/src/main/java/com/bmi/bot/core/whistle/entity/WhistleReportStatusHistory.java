package com.bmi.bot.core.whistle.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "whistle_report_status_history")
public class WhistleReportStatusHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "report_id", nullable = false, length = 64)
    private String reportId;

    @Column(name = "from_status", nullable = false, length = 16)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 16)
    private String toStatus;

    @Column(name = "note")
    private String note;
}


