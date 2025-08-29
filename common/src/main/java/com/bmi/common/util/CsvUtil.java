package com.bmi.common.util;

import com.bmi.common.mapper.model.CsvConfig;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.List;

@Slf4j
public final class CsvUtil {

    private CsvUtil() {
        // utility class should not be instantiated
    }

    public static CsvSchema apply(CsvSchema schema, CsvConfig config) {
        CsvSchema schemaResult = schema.withColumnSeparator(config.getDelimiter())
            .withNullValue(config.getNullValue())
            .withLineSeparator(config.getLineSeparator());
        if (config.isUseQuote()) {
            schemaResult = schemaResult.withQuoteChar(config.getQuoteChar());
        } else {
            schemaResult = schemaResult.withoutQuoteChar();
        }

        if (config.isUseHeader()) {
            schemaResult = schemaResult.withHeader();
        } else {
            schemaResult = schemaResult.withoutHeader();
        }

        if (config.isUseEscapeChar()) {
            schemaResult = schemaResult.withEscapeChar(config.getEscapeChar());
        } else {
            schemaResult = schemaResult.withoutEscapeChar();
        }
        return schemaResult;
    }

    public static void write(Appendable out, List<String> headers, List<Object> contents) {
        try (CSVPrinter printer = new CSVPrinter(out,
            CSVFormat.DEFAULT.withHeader(headers.toArray(new String[headers.size()])))) {
            printer.printRecords(contents);
            printer.flush();
            printer.close();
        } catch (IOException e) {
            log.error("Error when generating CSV file", e);
        }
    }

    public static Iterable<CSVRecord> parse(MultipartFile file, List<String> headers) {
        Iterable<CSVRecord> records;
        try {
            records = CSVFormat.DEFAULT
                .withHeader(headers.toArray(new String[headers.size()]))
                .withSkipHeaderRecord(true)
                .withTrim()
                .parse(new InputStreamReader(file.getInputStream(), Charset.defaultCharset()))
                .getRecords();
        } catch (IOException e) {
            records = Collections.emptyList();
            log.error("Error when reading CSV file", e);
        }
        return records;
    }
}
