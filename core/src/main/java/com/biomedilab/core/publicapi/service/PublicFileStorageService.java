package com.biomedilab.core.publicapi.service;

import org.springframework.web.multipart.MultipartFile;

public interface PublicFileStorageService {
    String store(MultipartFile file, String categoryCode, String docType);
}


