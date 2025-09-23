package com.bmi.bot.core.publicapi.service;

import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicMastersResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;

public interface PublicApplicationService {
    PublicBootstrapResponse bootstrap(String categoryCode);
    PublicCoverageResponse coverage(String categoryCode, String postal);
    PublicMastersResponse masters(String categoryCode, String keys);
    PublicApplicationSubmitResponse submit(String categoryCode, PublicApplicationSubmitRequest request);
    PublicApplicationStatusResponse status(String categoryCode, String applicationNo);
    PublicApplicationStatusResponse.RevisionInfo getRevision(String categoryCode, String applicationNo);
    boolean submitRevision(String categoryCode, String applicationNo, PublicRevisionRequest request);
    String storeFile(String categoryCode, String docType, org.springframework.web.multipart.MultipartFile file);
}


