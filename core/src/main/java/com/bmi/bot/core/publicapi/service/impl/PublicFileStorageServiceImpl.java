package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.publicapi.service.PublicFileStorageService;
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
public class PublicFileStorageServiceImpl implements PublicFileStorageService {

    private final com.bmi.common.storage.ObjectStorageService objectStorageService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @Override
    public String store(MultipartFile file, String categoryCode, String docType) {
        log.info("Public upload request: category='{}', docType='{}', original='{}', size={}B, bucket='{}'",
            categoryCode,
            docType,
            file.getOriginalFilename(),
            file.getSize(),
            publicBucket);
        try {
            byte[] bytes = file.getBytes();
            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
            String fileId = UUID.randomUUID().toString();
            String key = "public/" + categoryCode + "/" + docType + "/" + fileId + ext;
            log.info("Attempting S3 upload: bucket='{}', key='{}'", publicBucket, key);
            objectStorageService.upload(publicBucket, key, bytes, file.getContentType());
            log.info("Stored public file to S3: s3://{}/{} ({} bytes)", publicBucket, key, file.getSize());
            return fileId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file to object storage", e);
        }
    }
}


