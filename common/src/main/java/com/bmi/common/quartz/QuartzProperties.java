package com.bmi.common.quartz;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

@ConfigurationProperties(prefix = "spring.quartz")
@Getter
@Setter
public class QuartzProperties {

    private List<String> tables = Arrays.asList(
        "QRTZ_FIRED_TRIGGERS",
        "QRTZ_PAUSED_TRIGGER_GRPS",
        "QRTZ_SCHEDULER_STATE",
        "QRTZ_LOCKS",
        "QRTZ_SIMPLE_TRIGGERS",
        "QRTZ_SIMPROP_TRIGGERS",
        "QRTZ_CRON_TRIGGERS",
        "QRTZ_BLOB_TRIGGERS",
        "QRTZ_TRIGGERS",
        "QRTZ_JOB_DETAILS",
        "QRTZ_CALENDARS"
    );

    private List<String> locations = Collections.singletonList(
        "classpath:/org/quartz/impl/jdbcjobstore/tables_postgres.sql"
    );

    private Properties properties;
}
