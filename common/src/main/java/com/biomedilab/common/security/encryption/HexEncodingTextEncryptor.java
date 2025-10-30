package com.biomedilab.common.security.encryption;

import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.codec.Utf8;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.encrypt.TextEncryptor;

/**
 * Copied from org.springframework.security.crypto.encrypt.HexEncodingTextEncryptor because the original class is
 * package private.
 */
public class HexEncodingTextEncryptor implements TextEncryptor {

    private final BytesEncryptor encryptor;

    HexEncodingTextEncryptor(BytesEncryptor encryptor) {
        this.encryptor = encryptor;
    }

    public String encrypt(String text) {
        return new String(Hex.encode(encryptor.encrypt(Utf8.encode(text))));
    }

    public String decrypt(String encryptedText) {
        return Utf8.decode(encryptor.decrypt(Hex.decode(encryptedText)));
    }
}
