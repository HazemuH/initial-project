package com.bmi.bot.core.whistle.service;

import org.springframework.web.multipart.MultipartFile;

public interface WhistleFileService {
    String upload(MultipartFile file);
}


