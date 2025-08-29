package com.bmi.common.security.encryption;

import com.bmi.common.helper.ContextLookUpHelper;
import org.springframework.security.crypto.encrypt.BytesEncryptor;

import java.nio.charset.StandardCharsets;

import static com.bmi.common.security.encryption.EncryptionConfiguration.BYTES_ENCRYPTOR_BEAN_NAME;

public final class EncryptionUtil {

    private EncryptionUtil() {
        //should not be instantiated
    }

    public static byte[] encrypt(String value) {
        BytesEncryptor bytesEncryptor = (BytesEncryptor) ContextLookUpHelper.getBean(BYTES_ENCRYPTOR_BEAN_NAME);
        return bytesEncryptor.encrypt(value.getBytes(StandardCharsets.UTF_8));
    }

    public static String decrypt(byte[] bytes) {
        BytesEncryptor bytesEncryptor = (BytesEncryptor) ContextLookUpHelper.getBean(BYTES_ENCRYPTOR_BEAN_NAME);
        return new String(bytesEncryptor.decrypt(bytes), StandardCharsets.UTF_8);
    }
}
