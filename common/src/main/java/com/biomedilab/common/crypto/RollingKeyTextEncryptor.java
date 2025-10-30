package com.biomedilab.common.crypto;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.encrypt.TextEncryptor;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class RollingKeyTextEncryptor implements TextEncryptor {

    private static final String ENCODED_FORMAT = "%s:%s";
    private static final Pattern ENCODED_REGEX = Pattern.compile("^([^:]+):(.+)$");

    private final Map<String, TextEncryptor> prefixToEncryptor;
    private final String chosenPrefix;

    @Override
    public String encrypt(final String text) {
        final TextEncryptor encryptor = prefixToEncryptor.get(chosenPrefix);
        return String.format(ENCODED_FORMAT, chosenPrefix, encryptor.encrypt(text));
    }

    @Override
    public String decrypt(final String encryptedText) {
        final Matcher matches = ENCODED_REGEX.matcher(encryptedText);

        if (matches.find() && matches.groupCount() == 2) {
            final String prefix = matches.group(1);
            final String encrypted = matches.group(2);
            return getEncryptor(prefix).decrypt(encrypted);
        } else {
            return prefixToEncryptor.get(chosenPrefix).decrypt(encryptedText);
        }
    }

    private TextEncryptor getEncryptor(final String prefix) {
        return prefixToEncryptor.containsKey(prefix) ? prefixToEncryptor.get(prefix) : prefixToEncryptor.get(chosenPrefix);
    }
}
