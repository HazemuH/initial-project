package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.publicapi.service.PublicFileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicFileStorageServiceImpl implements PublicFileStorageService {

    private static final Path ROOT = Paths.get("/opt/sharing/uploads");

    @Override
    public String store(MultipartFile file, String categoryCode, String docType) {
        try {
            Files.createDirectories(ROOT);
            String fileId = UUID.randomUUID().toString();
            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
            Path target = ROOT.resolve(categoryCode + "/" + docType + "/" + fileId + ext);
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            log.info("Stored public file: {} -> {} ({} bytes)", original, target, file.getSize());
            return fileId;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }
}


