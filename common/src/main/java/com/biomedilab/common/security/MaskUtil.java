package com.biomedilab.common.security;

public final class MaskUtil {

    private static final int UNMASKED_DIVISOR = 3;
    private static final char MASK_CHARACTER = '*';

    private MaskUtil() {}

    public static String maskEmailAddress(String emailAddress) {
        int domainStartIndex = emailAddress.indexOf('@');
        String mainPart = emailAddress.substring(0, domainStartIndex);
        String domainPart = emailAddress.substring(domainStartIndex);
        return maskText(mainPart) + domainPart;
    }

    public static String maskText(String text) {
        int unmaskedCharCount;
        if (text.length() > UNMASKED_DIVISOR) {
            unmaskedCharCount = text.length() / UNMASKED_DIVISOR;
        } else {
            unmaskedCharCount =  text.length() > 1 ? 1 : 0;
        }

        StringBuilder stringBuilder = new StringBuilder(text);
        for (int i = unmaskedCharCount; i < text.length(); i++) {
            stringBuilder.setCharAt(i, MASK_CHARACTER);
        }

        return stringBuilder.toString();
    }
}
