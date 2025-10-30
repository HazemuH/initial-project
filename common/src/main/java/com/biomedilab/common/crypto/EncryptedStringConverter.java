package com.biomedilab.common.crypto;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.encrypt.TextEncryptor;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import static com.biomedilab.common.constant.CommonConstant.ROLLING_KEY_TEXT_ENCRYPTOR;

@Converter
@RequiredArgsConstructor
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    @Qualifier(ROLLING_KEY_TEXT_ENCRYPTOR)
    private final TextEncryptor textEncryptor;

    @Override
    public String convertToDatabaseColumn(final String plaintext) {
        return textEncryptor.encrypt(plaintext == null ? "" : plaintext);
    }

    @Override
    public String convertToEntityAttribute(final String ciphertext) {
        try {
            return textEncryptor.decrypt(ciphertext == null ? "" : ciphertext);
        } catch (final ArrayIndexOutOfBoundsException | IllegalStateException | IllegalArgumentException e) {
            // Failure to decrypt means the value stored in database is still plaintext (not yet migrated)
            return ciphertext;
        }
    }
}
