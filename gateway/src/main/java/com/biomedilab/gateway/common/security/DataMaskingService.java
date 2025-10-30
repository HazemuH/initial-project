package com.biomedilab.gateway.common.security;

import org.springframework.stereotype.Service;

/**
 * Service for masking sensitive data in logs and API responses
 * Implements various masking strategies for different data types
 */
@Service
public class DataMaskingService {
    
    private static final String MASK_CHAR = "*";
    private static final int MIN_VISIBLE_LENGTH = 3;
    private static final String AT_SYMBOL = "@";
    private static final String PLUS = "+";
    private static final String DOT_REGEX = "\\.";
    private static final String DIGITS_ONLY_REGEX = "[^0-9]";
    private static final int MIN_PHONE_LENGTH = 10;
    private static final int MIN_CREDIT_CARD_LENGTH = 12;
    private static final int MIN_NATIONAL_ID_LENGTH = 8;
    private static final int MIN_ACCOUNT_LENGTH = 6;
    private static final int SHORT_GENERIC_THRESHOLD = 2;
    private static final int GENERIC_SIMPLE_MASK_THRESHOLD = 4;
    private static final int IPV4_PARTS = 4;
    private static final String DEFAULT_MASK_THREE = "***";
    
    /**
     * Mask email address
     * Example: john.doe@example.com -> jo***@example.com
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains(AT_SYMBOL)) {
            return DEFAULT_MASK_THREE;
        }
        
        String[] parts = email.split(AT_SYMBOL);
        String localPart = parts[0];
        String domain = parts[1];
        
        if (localPart.length() <= MIN_VISIBLE_LENGTH) {
            return MASK_CHAR.repeat(3) + AT_SYMBOL + domain;
        }
        
        int visibleLength = Math.min(2, localPart.length() / 2);
        return localPart.substring(0, visibleLength) + 
               MASK_CHAR.repeat(3) + AT_SYMBOL + domain;
    }
    
    /**
     * Mask phone number
     * Example: +62812345678901 -> +628***901
     */
    public String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < MIN_PHONE_LENGTH) {
            return MASK_CHAR.repeat(6);
        }
        
        // Keep country code and first 3 digits, last 3 digits
        if (phone.startsWith(PLUS)) {
            return phone.substring(0, 5) + MASK_CHAR.repeat(3) + 
                   phone.substring(phone.length() - 3);
        }
        return phone.substring(0, 3) + MASK_CHAR.repeat(4) + 
               phone.substring(phone.length() - 3);
    }
    
    /**
     * Mask national ID
     * Example: 3275012345678901 -> ************8901
     */
    public String maskNationalId(String id) {
        if (id == null || id.length() < MIN_NATIONAL_ID_LENGTH) {
            return MASK_CHAR.repeat(8);
        }
        
        return MASK_CHAR.repeat(id.length() - 4) + 
               id.substring(id.length() - 4);
    }
    
    /**
     * Mask credit card number
     * Example: 1234567890123456 -> 1234********3456
     */
    public String maskCreditCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < MIN_CREDIT_CARD_LENGTH) {
            return MASK_CHAR.repeat(MIN_CREDIT_CARD_LENGTH);
        }
        
        String cleaned = cardNumber.replaceAll(DIGITS_ONLY_REGEX, "");
        if (cleaned.length() < MIN_CREDIT_CARD_LENGTH) {
            return MASK_CHAR.repeat(MIN_CREDIT_CARD_LENGTH);
        }
        
        return cleaned.substring(0, 4) + 
               MASK_CHAR.repeat(cleaned.length() - 8) + 
               cleaned.substring(cleaned.length() - 4);
    }
    
    /**
     * Mask bank account number
     * Example: 1234567890 -> 123****890
     */
    public String maskBankAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < MIN_ACCOUNT_LENGTH) {
            return MASK_CHAR.repeat(MIN_ACCOUNT_LENGTH);
        }
        
        int visibleStart = Math.min(3, accountNumber.length() / 3);
        int visibleEnd = Math.min(3, accountNumber.length() / 3);
        
        return accountNumber.substring(0, visibleStart) + 
               MASK_CHAR.repeat(accountNumber.length() - visibleStart - visibleEnd) + 
               accountNumber.substring(accountNumber.length() - visibleEnd);
    }
    
    /**
     * Mask generic sensitive data
     * Shows only first and last characters
     */
    public String maskGeneric(String data) {
        if (data == null || data.length() <= SHORT_GENERIC_THRESHOLD) {
            return MASK_CHAR.repeat(3);
        }
        
        if (data.length() <= GENERIC_SIMPLE_MASK_THRESHOLD) {
            return data.charAt(0) + MASK_CHAR.repeat(2) + data.charAt(data.length() - 1);
        }
        
        int maskLength = Math.max(3, data.length() - 2);
        return data.charAt(0) + MASK_CHAR.repeat(maskLength) + data.charAt(data.length() - 1);
    }
    
    /**
     * Mask IP address
     * Example: 192.168.1.100 -> 192.168.***.***
     */
    public String maskIpAddress(String ip) {
        if (ip == null || !ip.contains(".")) {
            return MASK_CHAR.repeat(7);
        }
        
        String[] parts = ip.split(DOT_REGEX);
        if (parts.length != IPV4_PARTS) {
            return MASK_CHAR.repeat(7);
        }
        
        return parts[0] + "." + parts[1] + "." + MASK_CHAR.repeat(3) + "." + MASK_CHAR.repeat(3);
    }
} 