package com.biomedilab.common.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "user")
@Getter
@Setter
public class UserProperties {

    private long accountLockoutDuration = 86400;

    private long accountLockoutThreshold = 10;

    private Restriction restriction = new Restriction();

    @Getter
    @Setter
    public static class Restriction {

        public static final String ROLE_PREFIX = "ROLE_";

        private List<String> ipAddress = new ArrayList<>();

        private List<String> roles = new ArrayList<>();
    }
}
