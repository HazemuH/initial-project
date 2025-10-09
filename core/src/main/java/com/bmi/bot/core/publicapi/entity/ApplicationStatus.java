package com.bmi.bot.core.publicapi.entity;

/**
 * Canonical application statuses used across admin and public flows.
 */
public enum ApplicationStatus {
    NEED_CHECK,
    READY_TO_REVIEW,
    IN_REVISION,
    IN_DATA_VALIDATION,
    READY_TO_SENT,
    APPROVED,
    REJECTED
}


