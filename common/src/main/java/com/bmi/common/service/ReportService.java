package com.bmi.common.service;

import com.bmi.common.enums.ReportType;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.Map;

public interface ReportService {

    void generatePdfReport(HttpServletResponse response, Map<String, String> responseHeaders,
        Map<String, Object> params, ReportType reportType);

    void generatePdfReport(HttpServletResponse response, Map<String, String> responseHeaders,
                           Map<String, Object> params, Collection<?> fields, ReportType reportType);

    void generateXlsReport(HttpServletResponse response, Map<String, String> responseHeaders,
        Map<String, Object> params, ReportType reportType);
}
