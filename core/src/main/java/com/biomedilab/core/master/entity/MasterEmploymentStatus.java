package com.biomedilab.core.master.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "master_employment_statuses")
public class MasterEmploymentStatus extends MasterBase {
}


