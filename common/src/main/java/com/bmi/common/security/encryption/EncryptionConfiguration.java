package com.bmi.common.security.encryption;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableConfigurationProperties(EncryptionProperties.class)
@RequiredArgsConstructor
public class EncryptionConfiguration {

    public static final String BYTES_ENCRYPTOR_BEAN_NAME = "bytesEncryptor";
    public static final String TEXT_ENCRYPTOR_BEAN_NAME = "textEncryptor";

    private final EncryptionProperties properties;

    @Bean(BYTES_ENCRYPTOR_BEAN_NAME)
    public BytesEncryptor bytesEncryptor() {
        return getRollingKeyBytesEncryptorBuilder().build();
    }

    @Bean(TEXT_ENCRYPTOR_BEAN_NAME)
    public TextEncryptor textEncryptor() {
        BytesEncryptor bytesEncryptor = getRollingKeyBytesEncryptorBuilder()
            .oldEncryptor(Encryptors.stronger(properties.getPassword(), properties.getSalt()))
            .build();
        return new HexEncodingTextEncryptor(bytesEncryptor);
    }

    private RollingKeyBytesEncryptor.RollingKeyBytesEncryptorBuilder getRollingKeyBytesEncryptorBuilder() {
        return RollingKeyBytesEncryptor.builder()
            .oldEncryptor(Encryptors.standard(properties.getPassword(), properties.getSalt()))
            .bytesEncryptors(getBytesEncryptorsMap())
            .currentKeyId(properties.getCurrentKeyId());
    }

    private Map<String, BytesEncryptor> getBytesEncryptorsMap() {
        return properties.getKeys()
            .entrySet()
            .stream()
            .collect(
                Collectors.toMap(
                    entry -> entry.getKey(),
                    entry -> Encryptors.stronger(entry.getValue().getPassword(), entry.getValue().getSalt())
                )
            );
    }
}
