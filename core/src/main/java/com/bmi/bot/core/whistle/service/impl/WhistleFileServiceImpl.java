package com.bmi.bot.core.whistle.service.impl;

import com.bmi.bot.core.whistle.service.WhistleFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhistleFileServiceImpl implements WhistleFileService {

    private final com.bmi.common.storage.ObjectStorageService objectStorageService;

    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @Override
    public String upload(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
            String fileId = UUID.randomUUID().toString();
            String key = "public/whistle/" + fileId + ext;
            log.info("Whistle upload: bucket='{}', key='{}'", publicBucket, key);
            objectStorageService.upload(publicBucket, key, bytes, file.getContentType());
            return fileId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload whistle file", e);
        }
    }
}


