package com.bmi.common.converter;

import com.bmi.common.security.EncryptionUtil;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.math.BigDecimal;

@Converter
public class BigDecimalConverter implements AttributeConverter<BigDecimal, byte[]> {

    @Override
    public byte[] convertToDatabaseColumn(BigDecimal bigDecimal) {
        if (bigDecimal != null) {
            return EncryptionUtil.encrypt(bigDecimal);
        }
        return null;
    }

    @Override
    public BigDecimal convertToEntityAttribute(byte[] bytes) {
        BigDecimal result = BigDecimal.ZERO;
        if (bytes != null) {
            result = EncryptionUtil.decrypt(bytes);
        }
        return result;
    }
}