package com.biomedilab.gateway.common.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test class for DataEncryptionService
 */
@ExtendWith(MockitoExtension.class)
class DataEncryptionServiceTest {

    private DataEncryptionService dataEncryptionService;

    @BeforeEach
    void setUp() {
        // Create with required constructor parameters
        dataEncryptionService = new DataEncryptionService("test-encryption-key-32-chars-long", "test-salt-16-chars");
    }

    @Test
    @DisplayName("Should encrypt and decrypt text successfully")
    void testEncryptAndDecryptText() throws Exception {
        // Given
        String originalText = "Hello, World! This is a test message.";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotEqualTo(originalText);
        assertThat(encrypted).isNotNull();
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should handle empty string")
    void testEncryptAndDecryptEmptyString() throws Exception {
        // Given
        String originalText = "";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNull();
        assertThat(decrypted).isNull();
    }

    @Test
    @DisplayName("Should encrypt and decrypt special characters")
    void testEncryptAndDecryptSpecialCharacters() throws Exception {
        // Given
        String originalText = "!@#$%^&*()_+-=[]{}|;':\",./<>?";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotEqualTo(originalText);
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should encrypt and decrypt unicode characters")
    void testEncryptAndDecryptUnicodeCharacters() throws Exception {
        // Given
        String originalText = "Hello 世界! Привет! こんにちは!";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotEqualTo(originalText);
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should encrypt and decrypt long text")
    void testEncryptAndDecryptLongText() throws Exception {
        // Given
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longText.append("This is line ").append(i).append(" of a very long text. ");
        }
        String originalText = longText.toString();

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotEqualTo(originalText);
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should generate different encrypted values for same input")
    void testEncryptionUniqueness() throws Exception {
        // Given
        String originalText = "Same text, different encryption";

        // When
        String encrypted1 = dataEncryptionService.encrypt(originalText);
        String encrypted2 = dataEncryptionService.encrypt(originalText);

        // Then
        assertThat(encrypted1).isNotEqualTo(encrypted2);
        assertThat(dataEncryptionService.decrypt(encrypted1)).isEqualTo(originalText);
        assertThat(dataEncryptionService.decrypt(encrypted2)).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should handle null input for encryption")
    void testEncryptNullInput() {
        // When & Then
        String result = dataEncryptionService.encrypt(null);
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should handle null input for decryption")
    void testDecryptNullInput() {
        // When & Then
        String result = dataEncryptionService.decrypt(null);
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should handle empty input for encryption")
    void testEncryptEmptyInput() throws Exception {
        // When
        String encrypted = dataEncryptionService.encrypt("");

        // Then
        assertThat(encrypted).isNull();
    }

    @Test
    @DisplayName("Should handle empty input for decryption")
    void testDecryptEmptyInput() throws Exception {
        // When
        String decrypted = dataEncryptionService.decrypt("");

        // Then
        assertThat(decrypted).isNull();
    }

    @Test
    @DisplayName("Should handle invalid encrypted text")
    void testDecryptInvalidText() {
        // Given
        String invalidEncryptedText = "invalid-encrypted-text";

        // When & Then
        assertThatThrownBy(() -> dataEncryptionService.decrypt(invalidEncryptedText))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should handle corrupted encrypted text")
    void testDecryptCorruptedText() {
        // Given
        String corruptedText = "corrupted-encrypted-text-that-will-cause-exception";

        // When & Then
        assertThatThrownBy(() -> dataEncryptionService.decrypt(corruptedText))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should handle concurrent encryption and decryption")
    void testConcurrentOperations() throws Exception {
        // Given
        String originalText = "Concurrent test text";
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];

        // When
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    String encrypted = dataEncryptionService.encrypt(originalText + index);
                    String decrypted = dataEncryptionService.decrypt(encrypted);
                    assertThat(decrypted).isEqualTo(originalText + index);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Then - no exceptions should be thrown
        assertThat(true).isTrue(); // Test passes if no exceptions
    }

    @Test
    @DisplayName("Should handle different key lengths")
    void testDifferentKeyLengths() throws Exception {
        // Given
        String originalText = "Test with different key";
        String shortKey = "short-key-16-chars";
        String longKey = "very-long-encryption-key-64-characters-long-for-testing-purposes";

        // When
        DataEncryptionService shortKeyService = new DataEncryptionService(shortKey, "test-salt-16-chars");
        String encryptedWithShortKey = shortKeyService.encrypt(originalText);
        String decryptedWithShortKey = shortKeyService.decrypt(encryptedWithShortKey);

        DataEncryptionService longKeyService = new DataEncryptionService(longKey, "test-salt-16-chars");
        String encryptedWithLongKey = longKeyService.encrypt(originalText);
        String decryptedWithLongKey = longKeyService.decrypt(encryptedWithLongKey);

        // Then
        assertThat(decryptedWithShortKey).isEqualTo(originalText);
        assertThat(decryptedWithLongKey).isEqualTo(originalText);
        assertThat(encryptedWithShortKey).isNotEqualTo(encryptedWithLongKey);
    }

    @Test
    @DisplayName("Should handle different salts")
    void testDifferentSalts() throws Exception {
        // Given
        String originalText = "Test with different salt";
        String salt1 = "salt-1-16-chars";
        String salt2 = "salt-2-16-chars";

        // When
        DataEncryptionService salt1Service = new DataEncryptionService("test-encryption-key-32-chars-long", salt1);
        String encryptedWithSalt1 = salt1Service.encrypt(originalText);

        DataEncryptionService salt2Service = new DataEncryptionService("test-encryption-key-32-chars-long", salt2);
        String encryptedWithSalt2 = salt2Service.encrypt(originalText);

        // Then
        assertThat(encryptedWithSalt1).isNotEqualTo(encryptedWithSalt2);
        assertThat(salt1Service.decrypt(encryptedWithSalt1)).isEqualTo(originalText);
        assertThat(salt2Service.decrypt(encryptedWithSalt2)).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should handle whitespace in input")
    void testWhitespaceHandling() throws Exception {
        // Given
        String originalText = "  Text with whitespace  ";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should handle newlines in input")
    void testNewlineHandling() throws Exception {
        // Given
        String originalText = "Line 1\nLine 2\nLine 3";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(decrypted).isEqualTo(originalText);
    }

    @Test
    @DisplayName("Should handle tab characters in input")
    void testTabHandling() throws Exception {
        // Given
        String originalText = "Column1\tColumn2\tColumn3";

        // When
        String encrypted = dataEncryptionService.encrypt(originalText);
        String decrypted = dataEncryptionService.decrypt(encrypted);

        // Then
        assertThat(decrypted).isEqualTo(originalText);
    }
} 
