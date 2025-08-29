package com.bmi.common.service.impl;

import com.bmi.common.enums.ReportType;
import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class JasperReportServiceImpl implements ReportService {

    private static SimpleXlsxReportConfiguration reportConfig = new SimpleXlsxReportConfiguration();

    @Override
    public void generatePdfReport(HttpServletResponse response, Map<String, String> responseHeaders, Map<String, Object> params, ReportType reportType) {
        try {
            JasperPrint jasperPrint = generateReport(reportType.getRelativeFilePath(), params, reportType.getDataKey());
            response.setContentType("application/pdf");

            Optional.ofNullable(responseHeaders).orElse(Collections.singletonMap("Content-disposition", "inline"))
                .forEach(response::setHeader);

            try (OutputStream outStream = response.getOutputStream()) {
                JasperExportManager.exportReportToPdfStream(jasperPrint, outStream);
            }
        } catch (JRException | IOException e) {
            log.warn(e.getMessage());
            throw new ApplicationException(CommonErrorCode.ERROR_WHEN_GENERATE_REPORT, "Error when generating report");
        }
    }

    @Override
    public void generateXlsReport(HttpServletResponse response, Map<String, String> responseHeaders, Map<String, Object> params, ReportType reportType) {
        try {
            JasperPrint jasperPrint = generateReport(reportType.getRelativeFilePath(), params, reportType.getDataKey());
            response.setContentType("application/vnd.ms-excel");

            Optional.ofNullable(responseHeaders).orElse(Collections.singletonMap("Content-disposition", "attachment"))
                .forEach(response::setHeader);

            try (OutputStream outStream = response.getOutputStream()) {
                JRXlsxExporter exporter = new JRXlsxExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outStream));
                exporter.setConfiguration(reportConfig);
                exporter.exportReport();
            }
            reportConfig.setSheetNames(new String[] { "Sheet 1" });
        } catch (IOException | JRException e) {
            log.warn(e.getMessage());
            throw new ApplicationException(CommonErrorCode.ERROR_WHEN_GENERATE_REPORT, "Error when generating report");
        }
    }

    private JasperPrint generateReport(String reportLocation, Map<String, Object> params, String datakey)
        throws JRException, IOException {
        try (
            InputStream inputStream =
                Thread.currentThread().getContextClassLoader().getResourceAsStream(reportLocation)
        ) {
            if (datakey != null) {
                Collection<?> data = (Collection<?>) params.remove(datakey);
                JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
                return JasperFillManager.fillReport(inputStream, params, dataSource);
            } else {
                return JasperFillManager.fillReport(inputStream, params);
            }
        }
    }

    @Override
    public void generatePdfReport(HttpServletResponse response, Map<String, String> responseHeaders, Map<String, Object> params, Collection<?> fields, ReportType reportType) {
        try {
            JasperPrint jasperPrint = generateReport(reportType.getRelativeFilePath(), params, fields);
            response.setContentType("application/pdf");

            Optional.ofNullable(responseHeaders).orElse(Collections.singletonMap("Content-disposition", "inline"))
                .forEach(response::setHeader);

            try (OutputStream outStream = response.getOutputStream()) {
                JasperExportManager.exportReportToPdfStream(jasperPrint, outStream);
            }
        } catch (JRException | IOException e) {
            log.warn(e.getMessage());
            throw new ApplicationException(CommonErrorCode.ERROR_WHEN_GENERATE_REPORT, "Error when generating report");
        }
    }

    private JasperPrint generateReport(String reportLocation, Map<String, Object> params, Collection<?> fields) throws JRException, IOException {
        try (
            InputStream inputStream =
                Thread.currentThread().getContextClassLoader().getResourceAsStream(reportLocation)
        ) {
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(fields);
            return JasperFillManager.fillReport(inputStream, params, dataSource);
        }
    }
}
