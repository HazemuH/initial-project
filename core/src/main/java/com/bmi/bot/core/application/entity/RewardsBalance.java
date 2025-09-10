package com.bmi.bot.core.application.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "rewards_balance")
public class RewardsBalance {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "card_last4", nullable = false, length = 4)
    private String cardLast4;

    @Column(name = "available", nullable = false)
    private Integer available;

    @Column(name = "expiring", nullable = false)
    private Integer expiring;

    @Column(name = "expiry_date", length = 10)
    private String expiryDate;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        if (id == null) id = UUID.randomUUID().toString();
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}


