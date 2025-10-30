package com.biomedilab.common.base.service;

import com.biomedilab.common.web.wrapper.RejectionRequest;

public interface BaseApproveRejectService {

    void approve(String id);

    void reject(RejectionRequest rejectionRequest);

}
