package com.bmi.bot.core.publicapi.service;

import com.bmi.bot.core.publicapi.dto.StatusCheckRequest;
import com.bmi.bot.core.publicapi.dto.StatusOtpSendRequest;
import com.bmi.bot.core.publicapi.dto.StatusResponse;

public interface PublicStatusService {
    void sendOtp(String categoryCode, StatusOtpSendRequest request, String clientIp);
    StatusResponse checkStatus(String categoryCode, StatusCheckRequest request);
}


