package com.bmi.common.base.service;

import com.bmi.common.web.wrapper.RejectionRequest;

public interface BaseApproveRejectService {

    void approve(String id);

    void reject(RejectionRequest rejectionRequest);

}
