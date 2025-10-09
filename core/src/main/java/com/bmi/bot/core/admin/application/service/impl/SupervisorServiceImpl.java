package com.bmi.bot.core.admin.application.service.impl;

import com.bmi.bot.core.admin.application.service.SupervisorService;
import com.bmi.bot.core.admin.application.service.UserDirectoryClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupervisorServiceImpl implements SupervisorService {

    private final UserDirectoryClient userDirectoryClient;

    @Override
    public boolean hasSupervisor(String reviewerUsername) {
        try {
            String sup = userDirectoryClient.getSupervisorUsername(reviewerUsername);
            return sup != null && !sup.isBlank();
        } catch (Exception e) {
            return false;
        }
    }
}


