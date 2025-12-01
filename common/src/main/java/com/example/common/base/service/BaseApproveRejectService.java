package com.example.common.base.service;

import com.example.common.web.wrapper.RejectionRequest;

public interface BaseApproveRejectService {

    void approve(String id);

    void reject(RejectionRequest rejectionRequest);

}
