package com.bmi.common.security;

import com.bmi.common.helper.ContextLookUpHelper;
import org.springframework.security.crypto.encrypt.BytesEncryptor;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

public final class EncryptionUtil {

    private EncryptionUtil() {
        //should not be instantiated
    }

    public static byte[] encrypt(BigDecimal amount) {
        BytesEncryptor bytesEncryptor = (BytesEncryptor) ContextLookUpHelper.getBean("bytesEncryptor");
        return bytesEncryptor.encrypt(amount.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static BigDecimal decrypt(byte[] bytes) {
        BytesEncryptor bytesEncryptor = (BytesEncryptor) ContextLookUpHelper.getBean("bytesEncryptor");
        return new BigDecimal(new String(bytesEncryptor.decrypt(bytes), StandardCharsets.UTF_8));
    }
}
