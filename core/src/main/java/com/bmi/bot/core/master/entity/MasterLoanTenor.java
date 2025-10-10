package com.bmi.bot.core.master.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "master_loan_tenors")
public class MasterLoanTenor extends MasterBase {

    @Column(name = "months", nullable = false)
    private Integer months;
}


