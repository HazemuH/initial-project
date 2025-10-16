package com.bmi.bot.core.scheduler;

import com.bmi.bot.core.common.client.UtilityEmailClient;
import com.bmi.bot.core.publicapi.entity.RevisionRequest;
import com.bmi.bot.core.publicapi.repository.RevisionRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationSchedulers {

    private final RevisionRequestRepository revisionRequestRepository;
    private final UtilityEmailClient emailClient;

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

    // Revision reminders (D-3 and D-0)
    @Scheduled(cron = "${schedulers.revision-reminder.cron:0 0 8 * * *}")
    public void sendRevisionReminders() {
        try {
            var now = java.time.OffsetDateTime.now();
            var all = revisionRequestRepository.findAll();
            for (RevisionRequest rr : all) {
                if (!"OPEN".equalsIgnoreCase(rr.getStatus())) continue;
                if (rr.getDueDate() == null) continue;
                long days = java.time.Duration.between(now, rr.getDueDate()).toDays();
                boolean dueSoon = days == 3 || days == 0;
                if (!dueSoon) continue;
                try {
                    var app = rr.getApplication();
                    if (app == null) continue;
                    // extract email from payload
                    String email = null;
                    try {
                        var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(app.getPayloadJson());
                        var c1 = node.path("personal").path("contact").path("email");
                        if (c1.isTextual()) email = c1.asText();
                        if ((email == null || email.isBlank())) {
                            var c2 = node.path("contact").path("email");
                            if (c2.isTextual()) email = c2.asText();
                        }
                    } catch (Exception ignore) { }
                    if (email == null || email.isBlank()) continue;
                    String productName = app.getCategoryCode().equalsIgnoreCase("cc") ? "Credit Card" : "Personal Loan";
                    java.util.Map<String, Object> data = new java.util.HashMap<>();
                    data.put("title", days == 0 ? "Pengingat Revisi — Jatuh Tempo Hari Ini" : "Pengingat Revisi — D-" + days);
                    data.put("heading", data.get("title"));
                    data.put("applicationNumber", app.getApplicationNo());
                    data.put("product", productName);
                    data.put("itemsCount", 0);
                    data.put("url", "https://mayapada.co.id/public/" + app.getCategoryCode().toLowerCase() + "/status?no=" + app.getApplicationNo());
                    emailClient.sendEmail(new String[]{email}, null, null,
                        days == 0 ? "Revisi jatuh tempo hari ini" : "Pengingat revisi D-" + days,
                        "revision-requested",
                        data);
                } catch (Exception ignore) { }
            }
        } catch (Exception e) {
            log.warn("[scheduler] revision reminder error: {}", e.getMessage());
        }
    }
}


