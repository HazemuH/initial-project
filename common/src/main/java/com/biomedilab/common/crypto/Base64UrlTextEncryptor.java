package com.biomedilab.common.crypto;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.codec.Utf8;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.encrypt.TextEncryptor;

import java.util.Base64;

@RequiredArgsConstructor
public class Base64UrlTextEncryptor implements TextEncryptor {

    private final BytesEncryptor encryptor;

    @Override
    public String encrypt(final String text) {
        return Base64.getUrlEncoder().encodeToString(encryptor.encrypt(Utf8.encode(text)));
    }

    @Override
    public String decrypt(final String encryptedText) {
        return Utf8.decode(encryptor.decrypt(Base64.getUrlDecoder().decode(encryptedText)));
    }
}
