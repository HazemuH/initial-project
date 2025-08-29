package com.bmi.common.sms;

public interface SmsSender {

    void send(String phoneNumber, String message);
}
