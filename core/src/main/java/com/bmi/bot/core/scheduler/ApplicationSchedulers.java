package com.bmi.bot.core.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationSchedulers {

    // Trend Micro AV scan coordination (stub)
    @Scheduled(cron = "${schedulers.av-scan.cron:0 0 6 * * *}")
    public void coordinateAntivirusScan() {
        log.info("[scheduler] AV scan coordination tick");
        // TODO: implement batch discovery and coordination
    }

    // Outbound Excel to SFTP (stub)
    @Scheduled(cron = "${schedulers.outbound-sftp.cron:0 0 1 * * *}")
    public void generateOutboundAndSend() {
        log.info("[scheduler] Outbound SFTP generation tick");
        // TODO: build Excel for READY_TO_SENT and upload
    }

    // Inbound result parsing from SFTP (stub)
    @Scheduled(cron = "${schedulers.inbound-sftp.cron:0 */30 * * * *}")
    public void pollInboundAndApply() {
        log.info("[scheduler] Inbound SFTP parsing tick");
        // TODO: poll inbound folder and update statuses
    }
}


