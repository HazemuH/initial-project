package com.biomedilab.common.crypto;

import org.springframework.security.crypto.codec.Utf8;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class BlindIndexGenerator {

    private final Mac macInstance;

    public BlindIndexGenerator(final String algo, final String key) throws NoSuchAlgorithmException, InvalidKeyException {
        macInstance = Mac.getInstance(algo);
        final SecretKeySpec secretKey = new SecretKeySpec(Utf8.encode(key), algo);
        macInstance.init(secretKey);
    }

    public String generate(final String input) {
        return Base64.getEncoder().encodeToString(macInstance.doFinal(Utf8.encode(input)));
    }
}
