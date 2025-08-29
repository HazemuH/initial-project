package com.bmi.common.security.encryption;

import com.google.common.primitives.Bytes;
import lombok.Builder;
import lombok.Singular;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

@Builder
@Slf4j
public class RollingKeyBytesEncryptor implements BytesEncryptor {

    private static final String PREFIX_BOUNDARY = "$$"; // Borrow idea from Bcrypt, but using more $ characters
    private static final String PREFIX_FORMAT = PREFIX_BOUNDARY + "%s" + PREFIX_BOUNDARY;
    private static final int PREFIX_SAMPLE_LENGTH = 7;

    @Singular
    private final Map<String, BytesEncryptor> bytesEncryptors;
    private final BytesEncryptor oldEncryptor;
    private final String currentKeyId;

    @Override
    public byte[] encrypt(byte[] bytes) {
        String prefix = String.format(PREFIX_FORMAT, currentKeyId);
        byte[] prefixBytes = prefix.getBytes(StandardCharsets.UTF_8);

        BytesEncryptor encryptor = bytesEncryptors.get(currentKeyId);
        byte[] encryptedBytes = encryptor.encrypt(bytes);

        return Bytes.concat(prefixBytes, encryptedBytes);
    }

    @Override
    public byte[] decrypt(byte[] encryptedBytesWithPrefix) {
        Optional<String> keyId = determineKeyId(encryptedBytesWithPrefix);

        if (keyId.isPresent()) {
            return decrypt(keyId.get(), encryptedBytesWithPrefix);
        }

        return oldEncryptor.decrypt(encryptedBytesWithPrefix);
    }

    private Optional<String> determineKeyId(byte[] encryptedBytesWithPrefix) {
        byte[] prefixSampleBytes = Arrays.copyOf(encryptedBytesWithPrefix, PREFIX_SAMPLE_LENGTH);
        String prefixSample = new String(prefixSampleBytes, StandardCharsets.UTF_8);

        if (prefixSample.startsWith(PREFIX_BOUNDARY)) {
            int keyIdBeginIndex = PREFIX_BOUNDARY.length();
            int keyIdEndIndex = prefixSample.indexOf(PREFIX_BOUNDARY, keyIdBeginIndex);
            if (keyIdEndIndex != -1) {
                return Optional.of(prefixSample.substring(keyIdBeginIndex, keyIdEndIndex));
            }
        }

        return Optional.empty();
    }

    private byte[] decrypt(String keyId, byte[] encryptedBytesWithPrefix) {
        int prefixLength = 2 * PREFIX_BOUNDARY.length() + keyId.length();
        byte[] encryptedBytes = Arrays.copyOfRange(
            encryptedBytesWithPrefix,
            prefixLength,
            encryptedBytesWithPrefix.length
        );

        BytesEncryptor encryptor = bytesEncryptors.get(keyId);
        return encryptor.decrypt(encryptedBytes);
    }
}
