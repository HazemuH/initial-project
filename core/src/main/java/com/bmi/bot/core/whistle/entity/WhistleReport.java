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
@Table(name = "whistle_reports")
public class WhistleReport extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "ticket_no", nullable = false, length = 32)
    private String ticketNo;

    @Column(name = "reporter_name", length = 128)
    private String reporterName;

    @Column(name = "reporter_email", length = 128)
    private String reporterEmail;

    @Column(name = "reporter_phone", length = 32)
    private String reporterPhone;

    @Column(name = "category", nullable = false, length = 64)
    private String category;

    @Column(name = "reported_person_name", length = 128)
    private String reportedPersonName;

    @Column(name = "reported_person_position", length = 128)
    private String reportedPersonPosition;

    @Column(name = "time_of_incident", length = 128)
    private String timeOfIncident;

    @Column(name = "location", length = 256)
    private String location;

    @Column(name = "chronology", nullable = false)
    private String chronology;

    @Column(name = "nominal", length = 64)
    private String nominal;

    @Column(name = "attachment_file_id", length = 128)
    private String attachmentFileId;

    @Column(name = "admin_note")
    private String adminNote;

    @Column(name = "status", nullable = false, length = 16)
    private String status = "NEED_ACTION";
}
