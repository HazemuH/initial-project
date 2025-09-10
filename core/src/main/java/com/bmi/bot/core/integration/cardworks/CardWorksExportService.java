package com.bmi.bot.core.integration.cardworks;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardWorksExportService {

    private final ApplicationRepository applicationRepository;
    private final SftpService sftpService;

    public void exportApprovedToSftp(String host, int port, String user, String keyPath, String remoteDir) {
        List<Application> apps = applicationRepository.findAll();
        StringBuilder csv = new StringBuilder("applicationNumber,productCode,applicantId\n");
        apps.stream()
            .filter(a -> a.getStatus() == Application.ApplicationStatus.APPROVED)
            .forEach(a -> csv.append(a.getApplicationNumber()).append(',')
                .append(a.getProduct().getCode()).append(',')
                .append(a.getApplicantId()).append('\n'));
        byte[] data = csv.toString().getBytes(StandardCharsets.UTF_8);
        String filename = "export_" + LocalDate.now() + ".csv";
        sftpService.upload(host, port, user, keyPath, remoteDir, filename, data);
    }
}


