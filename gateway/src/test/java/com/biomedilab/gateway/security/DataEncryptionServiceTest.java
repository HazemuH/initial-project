package com.biomedilab.gateway.security;

import com.biomedilab.gateway.common.security.DataEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for DataEncryptionService
 */
class DataEncryptionServiceTest {
    
    private DataEncryptionService encryptionService;
    
    @BeforeEach
    void setUp() {
        // Use test keys - never use these in production
        String testMasterKey = "testMasterKey123456789012345678";
        String testMasterSalt = "testSalt12345678";
        
        encryptionService = new DataEncryptionService(testMasterKey, testMasterSalt);
    }
    
    @Test
    @DisplayName("Should encrypt and decrypt string successfully")
    void testEncryptDecrypt() {
        // Given
        String plaintext = "sensitive data";
        
        // When
        String encrypted = encryptionService.encrypt(plaintext);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(encrypted).isNotNull();
        assertThat(encrypted).isNotEqualTo(plaintext);
        assertThat(decrypted).isEqualTo(plaintext);
    }
    
    @Test
    @DisplayName("Should handle null values")
    void testNullValues() {
        // When
        String encryptedNull = encryptionService.encrypt(null);
        String decryptedNull = encryptionService.decrypt(null);
        
        // Then
        assertThat(encryptedNull).isNull();
        assertThat(decryptedNull).isNull();
    }
    
    @Test
    @DisplayName("Should handle empty strings")
    void testEmptyStrings() {
        // When
        String encryptedEmpty = encryptionService.encrypt("");
        String decryptedEmpty = encryptionService.decrypt("");
        
        // Then
        assertThat(encryptedEmpty).isNull();
        assertThat(decryptedEmpty).isNull();
    }
    
    @Test
    @DisplayName("Should produce different ciphertext for same plaintext")
    void testRandomization() {
        // Given
        String plaintext = "test data";
        
        // When
        String encrypted1 = encryptionService.encrypt(plaintext);
        String encrypted2 = encryptionService.encrypt(plaintext);
        
        // Then
        assertThat(encrypted1).isNotEqualTo(encrypted2); // Due to random IV
        assertThat(encryptionService.decrypt(encrypted1)).isEqualTo(plaintext);
        assertThat(encryptionService.decrypt(encrypted2)).isEqualTo(plaintext);
    }
    
    @Test
    @DisplayName("Should handle special characters")
    void testSpecialCharacters() {
        // Given
        String plaintext = "Special chars: !@#$%^&*()_+-=[]{}|;':\",./<>?`~\n\t";
        
        // When
        String encrypted = encryptionService.encrypt(plaintext);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(decrypted).isEqualTo(plaintext);
    }
    
    @Test
    @DisplayName("Should handle Unicode characters")
    void testUnicodeCharacters() {
        // Given
        String plaintext = "Unicode: 你好世界 🌍 émojis";
        
        // When
        String encrypted = encryptionService.encrypt(plaintext);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(decrypted).isEqualTo(plaintext);
    }
    
    @Test
    @DisplayName("Should fail decryption with tampered data")
    void testTamperedData() {
        // Given
        String plaintext = "sensitive data";
        String encrypted = encryptionService.encrypt(plaintext);
        
        // When - tamper with the encrypted data
        String tampered = encrypted.substring(0, encrypted.length() - 4) + "XXXX";
        
        // Then
        assertThatThrownBy(() -> encryptionService.decrypt(tampered))
            .isInstanceOf(DataEncryptionService.EncryptionException.class);
    }
    
    @Test
    @DisplayName("Should handle large data")
    void testLargeData() {
        // Given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append("Large data test ");
        }
        String plaintext = sb.toString();
        
        // When
        String encrypted = encryptionService.encrypt(plaintext);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(decrypted).isEqualTo(plaintext);
    }
} 