package com.bmi.common.mapper.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class CsvConfig {

    @Builder.Default
    private char delimiter = ',';

    @Builder.Default
    private String nullValue = "";

    @Builder.Default
    private char quoteChar = '"';

    @Builder.Default
    private boolean useQuote = true;

    @Builder.Default
    private boolean useHeader = true;

    @Builder.Default
    private char escapeChar = '\\';

    @Builder.Default
    private boolean useEscapeChar = true;

    @Builder.Default
    private String lineSeparator = "\r\n";

    // No-args constructor for compatibility
    public CsvConfig() {
        // Use default values
    }

    // Constructor with all parameters
    public CsvConfig(char delimiter, String nullValue, char quoteChar, boolean useQuote, 
                    boolean useHeader, char escapeChar, boolean useEscapeChar, String lineSeparator) {
        this.delimiter = delimiter;
        this.nullValue = nullValue;
        this.quoteChar = quoteChar;
        this.useQuote = useQuote;
        this.useHeader = useHeader;
        this.escapeChar = escapeChar;
        this.useEscapeChar = useEscapeChar;
        this.lineSeparator = lineSeparator;
    }

    // Manual getters since Lombok is not working
    public char getDelimiter() {
        return delimiter;
    }

    public String getNullValue() {
        return nullValue;
    }

    public char getQuoteChar() {
        return quoteChar;
    }

    public boolean isUseQuote() {
        return useQuote;
    }

    public boolean isUseHeader() {
        return useHeader;
    }

    public char getEscapeChar() {
        return escapeChar;
    }

    public boolean isUseEscapeChar() {
        return useEscapeChar;
    }

    public String getLineSeparator() {
        return lineSeparator;
    }

    // Manual builder since Lombok @Builder is not working
    public static CsvConfigBuilder builder() {
        return new CsvConfigBuilder();
    }

    public static class CsvConfigBuilder {
        private char delimiter = ',';
        private String nullValue = "";
        private char quoteChar = '"';
        private boolean useQuote = true;
        private boolean useHeader = true;
        private char escapeChar = '\\';
        private boolean useEscapeChar = true;
        private String lineSeparator = "\r\n";

        public CsvConfigBuilder delimiter(char delimiter) {
            this.delimiter = delimiter;
            return this;
        }

        public CsvConfigBuilder nullValue(String nullValue) {
            this.nullValue = nullValue;
            return this;
        }

        public CsvConfigBuilder quoteChar(char quoteChar) {
            this.quoteChar = quoteChar;
            return this;
        }

        public CsvConfigBuilder useQuote(boolean useQuote) {
            this.useQuote = useQuote;
            return this;
        }

        public CsvConfigBuilder useHeader(boolean useHeader) {
            this.useHeader = useHeader;
            return this;
        }

        public CsvConfigBuilder escapeChar(char escapeChar) {
            this.escapeChar = escapeChar;
            return this;
        }

        public CsvConfigBuilder useEscapeChar(boolean useEscapeChar) {
            this.useEscapeChar = useEscapeChar;
            return this;
        }

        public CsvConfigBuilder lineSeparator(String lineSeparator) {
            this.lineSeparator = lineSeparator;
            return this;
        }

        public CsvConfig build() {
            CsvConfig config = new CsvConfig();
            config.delimiter = this.delimiter;
            config.nullValue = this.nullValue;
            config.quoteChar = this.quoteChar;
            config.useQuote = this.useQuote;
            config.useHeader = this.useHeader;
            config.escapeChar = this.escapeChar;
            config.useEscapeChar = this.useEscapeChar;
            config.lineSeparator = this.lineSeparator;
            return config;
        }
    }

    public static CsvConfig defaultConfigWithoutHeader() {
        return CsvConfig.builder().useHeader(false).build();
    }

    public static CsvConfig defaultConfig() {
        return CsvConfig.builder().build();
    }
}
