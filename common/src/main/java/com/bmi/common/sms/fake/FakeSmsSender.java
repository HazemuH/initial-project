package com.bmi.common.sms.fake;

import com.bmi.common.sms.SmsSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class FakeSmsSender implements SmsSender {

    private static final List<Pair<String, String>> outbox = new ArrayList<>();

    @Override
    public void send(final String phoneNumber, final String message) {
        outbox.add(Pair.of(phoneNumber, message));
        log.info("Currently using FakeSmsSender: {}: {}", phoneNumber, message);
    }

    public List<Pair<String, String>> getOutbox() {
        return outbox;
    }
}
