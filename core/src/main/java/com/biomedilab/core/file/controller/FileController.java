package com.biomedilab.core.file.controller;

import com.biomedilab.core.file.dto.FileUploadResponse;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "Simple file upload for product assets")
public class FileController {

    private final ResponseService responseService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload a file", description = "Returns a fileId to reference in other requests")
    public ResponseEntity<ApiResponse<FileUploadResponse>> upload(@RequestPart("file") MultipartFile file) {
        // NOTE: Minimal stub - replace with real storage (S3/MinIO/local) and validations
        String fileId = UUID.randomUUID().toString();
        String filename = file.getOriginalFilename();
        String mimeType = file.getContentType();
        long size = file.getSize();
        log.info("Uploaded file: id={}, name={}, type={}, size={}", fileId, filename, mimeType, size);
        FileUploadResponse payload = new FileUploadResponse(fileId, filename, mimeType, size);
        return ResponseEntity.ok(responseService.success(payload, "Uploaded"));
    }
}


