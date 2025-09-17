package com.bmi.bot.core.whistle.service;

public interface CaptchaService {
    boolean validate(String token, String remoteIp);
}
