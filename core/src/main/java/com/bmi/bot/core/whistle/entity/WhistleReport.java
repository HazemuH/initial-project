package com.bmi.bot.core.whistle.entity;

import com.bmi.bot.core.product.entity.ProductCategory;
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
@Table(name = "whistle_reports")
public class WhistleReport extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "ticket_no", nullable = false, length = 32)
    private String ticketNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_id")
    private ProductCategory productCategory;

    @Column(name = "reporter_name", length = 128)
    private String reporterName;

    @Column(name = "reporter_email", length = 128)
    private String reporterEmail;

    @Column(name = "reporter_phone", length = 32)
    private String reporterPhone;

    @Column(name = "subject", nullable = false, length = 256)
    private String subject;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "attachment_file_id", length = 128)
    private String attachmentFileId;

    @Column(name = "status", nullable = false, length = 16)
    private String status = "NEW";
}
