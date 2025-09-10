package com.bmi.bot.core.integration.rewards;

import com.bmi.bot.core.application.service.SystemParamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class RewardsScheduler implements SchedulingConfigurer {

    private final RewardsImportService importService;
    private final SystemParamService systemParamService;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.addTriggerTask(this::runImport, new Trigger() {
            @Override
            public Instant nextExecution(TriggerContext triggerContext) {
                String expr = systemParamService
                    .getActive("system.schedulers", "rewards-import-cron")
                    .map(p -> p.getParamValue())
                    .orElse("0 0 2 * * *");
                return new CronTrigger(expr).nextExecution(triggerContext);
            }
        });
    }

    private void runImport() {
        String dir = systemParamService.getActive("system.integrations.rewards", "dw010-dir")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("DW010_DIR", "/incoming/dw010"));
        String file = systemParamService.getActive("system.integrations.rewards", "dw010-file")
            .map(p -> p.getParamValue()).orElseGet(() -> System.getenv().getOrDefault("DW010_FILE", "dw010.csv"));
        importService.importDw010(Path.of(dir, file));
    }
}


