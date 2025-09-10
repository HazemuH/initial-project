package com.bmi.bot.core.web;

import com.bmi.bot.core.integration.cardworks.CardWorksExportService;
import com.bmi.bot.core.integration.cardworks.CardWorksImportService;
import com.bmi.bot.core.integration.rewards.RewardsImportService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/integrations")
@RequiredArgsConstructor
public class IntegrationAdminController {

    private final CardWorksExportService exportService;
    private final CardWorksImportService importService;
    private final RewardsImportService rewardsImportService;
    private final com.bmi.bot.core.application.service.SystemParamService systemParamService;
    private final ResponseService responseService;

    @PostMapping("/cardworks/export/run")
    @PreAuthorize("hasPermission('INTEGRATION', 'EXECUTE')")
    public ResponseEntity<ApiResponse<Map<String, String>>> runExport() {
        String host = systemParamService.getActive("system.integrations.cardworks.sftp", "host")
            .map(p -> p.getParamValue()).orElse("localhost");
        int port = systemParamService.getActive("system.integrations.cardworks.sftp", "port")
            .map(p -> Integer.parseInt(p.getParamValue())).orElse(22);
        String user = systemParamService.getActive("system.integrations.cardworks.sftp", "user")
            .map(p -> p.getParamValue()).orElse("user");
        String key = systemParamService.getActive("system.integrations.cardworks.sftp", "key")
            .map(p -> p.getParamValue()).orElse("~/.ssh/id_rsa");
        String outDir = systemParamService.getActive("system.integrations.cardworks.sftp", "outgoing-dir")
            .map(p -> p.getParamValue()).orElse("/outgoing");
        exportService.exportApprovedToSftp(host, port, user, key, outDir);
        return responseService.toResponse(responseService.success(Map.of("status", "OK"), "Export triggered"));
    }

    @PostMapping("/cardworks/import/run")
    @PreAuthorize("hasPermission('INTEGRATION', 'EXECUTE')")
    public ResponseEntity<ApiResponse<Map<String, String>>> runImport() {
        String host = systemParamService.getActive("system.integrations.cardworks.sftp", "host")
            .map(p -> p.getParamValue()).orElse("localhost");
        int port = systemParamService.getActive("system.integrations.cardworks.sftp", "port")
            .map(p -> Integer.parseInt(p.getParamValue())).orElse(22);
        String user = systemParamService.getActive("system.integrations.cardworks.sftp", "user")
            .map(p -> p.getParamValue()).orElse("user");
        String key = systemParamService.getActive("system.integrations.cardworks.sftp", "key")
            .map(p -> p.getParamValue()).orElse("~/.ssh/id_rsa");
        String inDir = systemParamService.getActive("system.integrations.cardworks.sftp", "incoming-dir")
            .map(p -> p.getParamValue()).orElse("/incoming");
        String file = systemParamService.getActive("system.integrations.cardworks", "status-file")
            .map(p -> p.getParamValue()).orElse("status.csv");
        importService.importStatusFromSftp(host, port, user, key, inDir, file);
        return responseService.toResponse(responseService.success(Map.of("status", "OK"), "Import triggered"));
    }

    @PostMapping("/rewards/import/run")
    @PreAuthorize("hasPermission('INTEGRATION', 'EXECUTE')")
    public ResponseEntity<ApiResponse<Map<String, String>>> runRewardsImport() {
        String dir = systemParamService.getActive("system.integrations.rewards", "dw010-dir")
            .map(p -> p.getParamValue()).orElse("/incoming/dw010");
        String file = systemParamService.getActive("system.integrations.rewards", "dw010-file")
            .map(p -> p.getParamValue()).orElse("dw010.csv");
        rewardsImportService.importDw010(Path.of(dir, file));
        return responseService.toResponse(responseService.success(Map.of("status", "OK"), "Rewards import triggered"));
    }
}


