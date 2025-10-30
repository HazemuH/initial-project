package com.biomedilab.gateway.common.converter;

import com.biomedilab.gateway.common.security.DataEncryptionService;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * JPA AttributeConverter for automatic encryption/decryption of sensitive string fields
 * Applied to entity fields marked with @Convert(converter = EncryptedStringConverter.class)
 */
@Component
@Converter
@RequiredArgsConstructor
public class EncryptedStringConverter implements AttributeConverter<String, String> {
    
    private static final String ENCRYPTED_PREFIX = "ENC:";
    private final DataEncryptionService encryptionService;
    
    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        if (attribute.startsWith(ENCRYPTED_PREFIX)) {
            return attribute;
        }
        return ENCRYPTED_PREFIX + encryptionService.encrypt(attribute);
    }
    
    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        if (!dbData.startsWith(ENCRYPTED_PREFIX)) {
            // Value is not encrypted (seeded/plaintext); return as-is
            return dbData;
        }
        String cipher = dbData.substring(ENCRYPTED_PREFIX.length());
        return encryptionService.decrypt(cipher);
    }
} 