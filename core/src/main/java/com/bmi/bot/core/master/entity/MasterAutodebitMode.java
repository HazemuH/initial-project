package com.bmi.bot.core.master.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "master_autodebit_modes")
public class MasterAutodebitMode extends MasterBase {
}


