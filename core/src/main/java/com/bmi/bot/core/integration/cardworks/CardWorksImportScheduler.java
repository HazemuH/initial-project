package com.bmi.bot.core.integration.cardworks;

import com.bmi.bot.core.application.service.SystemParamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardWorksImportScheduler implements SchedulingConfigurer {

    private final CardWorksImportService importService;
    private final SystemParamService systemParamService;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.addTriggerTask(this::runImport, new Trigger() {
            @Override
            public Instant nextExecution(TriggerContext triggerContext) {
                String expr = systemParamService
                    .getActive("system.schedulers", "cardworks-import-cron")
                    .map(p -> p.getParamValue())
                    .orElse("0 45 1 * * *");
                return new CronTrigger(expr).nextExecution(triggerContext);
            }
        });
    }

    private void runImport() {
        String host = systemParamService.getActive("system.integrations.cardworks.sftp", "host")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("CW_SFTP_HOST", "localhost"));
        int port = systemParamService.getActive("system.integrations.cardworks.sftp", "port")
            .map(p -> Integer.parseInt(p.getParamValue()))
            .orElseGet(() -> Integer.parseInt(System.getenv().getOrDefault("CW_SFTP_PORT", "22")));
        String user = systemParamService.getActive("system.integrations.cardworks.sftp", "user")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("CW_SFTP_USER", "user"));
        String keyPath = systemParamService.getActive("system.integrations.cardworks.sftp", "key")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("CW_SFTP_KEY", "~/.ssh/id_rsa"));
        String remoteDir = systemParamService.getActive("system.integrations.cardworks.sftp", "incoming-dir")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("CW_SFTP_IN", "/incoming"));
        String filename = systemParamService.getActive("system.integrations.cardworks", "status-file")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("CW_SFTP_STATUS_FILE", "status.csv"));
        importService.importStatusFromSftp(host, port, user, keyPath, remoteDir, filename);
    }
}


