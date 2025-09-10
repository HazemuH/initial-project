package com.bmi.bot.core.integration.cardworks;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardWorksImportService {

    private final ApplicationRepository applicationRepository;
    private final SftpService sftpService;

    public void importStatusFromSftp(String host, int port, String user, String keyPath, String remoteDir, String filename) {
        byte[] data = sftpService.download(host, port, user, keyPath, remoteDir, filename);
        String csv = new String(data, StandardCharsets.UTF_8);
        String[] lines = csv.split("\n");
        // Expect header: applicationNumber,status,reason
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            String[] cols = line.split(",");
            if (cols.length >= 2) {
                String appNo = cols[0].trim();
                String status = cols[1].trim();
                applicationRepository.findByApplicationNumber(appNo).ifPresent(app -> {
                    if ("APPROVED".equalsIgnoreCase(status)) {
                        app.setStatus(Application.ApplicationStatus.APPROVED);
                    } else if ("REJECTED".equalsIgnoreCase(status)) {
                        app.setStatus(Application.ApplicationStatus.REJECTED);
                    }
                    applicationRepository.save(app);
                });
            }
        }
        log.info("Imported CardWorks status file: {}", filename);
    }
}


