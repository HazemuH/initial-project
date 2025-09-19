package com.bmi.bot.core.publicapi.service;

import com.bmi.bot.core.publicapi.dto.*;

public interface PublicApplicationService {
    PublicBootstrapResponse bootstrap(String categoryCode, String variantCode);
    PublicCoverageResponse coverage(String categoryCode, String postal);
    PublicMastersResponse masters(String categoryCode, String keys);
    PublicApplicationSubmitResponse submit(String categoryCode, PublicApplicationSubmitRequest request);
    PublicApplicationStatusResponse status(String categoryCode, String applicationNo);
    PublicApplicationStatusResponse.RevisionInfo getRevision(String categoryCode, String applicationNo);
    boolean submitRevision(String categoryCode, String applicationNo, PublicRevisionRequest request);
}


