package com.biomedilab.core.publicapi.service.impl;

import com.biomedilab.core.common.exception.ValidationException;
import com.biomedilab.core.publicapi.service.PublicFileStorageService;
import com.biomedilab.core.systemparam.service.SystemParameterService;
import com.biomedilab.common.error.CommonErrorCode;
import com.biomedilab.common.storage.ObjectStorageService;
import com.biomedilab.common.web.wrapper.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicFileStorageServiceImpl implements PublicFileStorageService {

    private final ObjectStorageService objectStorageService;
    private final SystemParameterService systemParameterService;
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
        // Enforce max size per doc type from system parameters (MB)
        try {
            long sizeBytes = file.getSize();
            String key = "upload.max-size-mb." + (docType == null ? "generic" : docType.toLowerCase(Locale.ROOT));
            int def = 5; // default 5MB
            int maxMb = systemParameterService.getInt(key, def);
            long maxBytes = (long) maxMb * 1024L * 1024L;
            if (sizeBytes > maxBytes) {
                throw new ValidationException(
                    "Validation failed",
                    List.of(ApiError.fieldError(
                        "file",
                        CommonErrorCode.FILE_TOO_LARGE.name(),
                        "File exceeds max size=" + maxMb + "MB"))
                );
            }
        } catch (ValidationException e) {
            throw e;
        } catch (Exception ignore) { /* if system param not available, continue with default */ }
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


