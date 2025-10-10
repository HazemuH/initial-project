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
@Table(name = "customer_applications")
public class CustomerApplication extends BaseEntity {
    @Column(name = "application_no", nullable = false, length = 64, unique = true)
    private String applicationNo;

    @Column(name = "category_code", nullable = false, length = 32)
    private String categoryCode;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "payload_json", nullable = false, columnDefinition = "text")
    private String payloadJson;

    @Column(name = "bootstrap_version", length = 64)
    private String bootstrapVersion;

    @Column(name = "applicant_nik", length = 32)
    private String applicantNik;

    @Column(name = "applicant_last_reject_at")
    private java.time.OffsetDateTime applicantLastRejectAt;

    @Column(name = "applicant_last_reject_source", length = 32)
    private String applicantLastRejectSource;
}


