package com.biomedilab.common.credential.model.enums;

import lombok.Getter;

import java.util.EnumSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum UserStatus {
    PENDING(false),
    ENABLED(true),
    DISABLED(false),
    BLOCKED(true);

    public static final EnumSet<UserStatus> ACTIVE;

    static {
        ACTIVE = Stream.of(values())
            .filter(UserStatus::isActive)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(UserStatus.class)));
    }

    private final boolean active;

    UserStatus(boolean active) {
        this.active = active;
    }
}
