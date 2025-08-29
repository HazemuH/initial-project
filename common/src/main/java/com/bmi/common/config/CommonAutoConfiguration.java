package com.bmi.common.config;

import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.bmi.common.autoconfigure.annotation.AutoConfigurationPackageScan;
import com.bmi.common.error.message.MessageSourceService;
import com.bmi.common.error.message.config.MessageSourceAutoConfiguration;
import com.bmi.common.helper.ContextLookUpHelper;
import com.bmi.common.helper.ServiceHelper;
import com.bmi.common.service.CurrentDateService;
import com.bmi.common.service.CurrentTimestampService;
import com.bmi.common.service.ReportService;
import com.bmi.common.service.impl.CurrentDateServiceImpl;
import com.bmi.common.service.impl.CurrentTimestampServiceImpl;
import com.bmi.common.service.impl.JasperReportServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;
import org.springframework.security.web.firewall.DefaultHttpFirewall;
import org.springframework.security.web.firewall.HttpFirewall;

import static com.fasterxml.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS;
import static com.fasterxml.jackson.dataformat.csv.CsvParser.Feature.IGNORE_TRAILING_UNMAPPABLE;
import static com.fasterxml.jackson.dataformat.csv.CsvParser.Feature.TRIM_SPACES;
import static com.fasterxml.jackson.dataformat.csv.CsvParser.Feature.WRAP_AS_ARRAY;

@AutoConfigurationPackageScan(basePackageClasses = { Jsr310JpaConverters.class })
@AutoConfigureAfter(value = { MessageSourceAutoConfiguration.class, JacksonAutoConfiguration.class })
@Configuration
public class CommonAutoConfiguration {

    @Bean
    public CurrentTimestampService currentTimestampService() {
        return new CurrentTimestampServiceImpl();
    }

    @Bean
    public CurrentDateService currentDateTimeService() {
        return new CurrentDateServiceImpl();
    }

    @Bean
    @Lazy(false)
    public ContextLookUpHelper contextLookUpHelper() {
        return new ContextLookUpHelper();
    }

    @Bean
    public ReportService reportService() {
        return new JasperReportServiceImpl();
    }

    @Bean
    public ServiceHelper serviceHelper(MessageSourceService messageSourceService) {
        return new ServiceHelper(messageSourceService);
    }

    @Bean
    public HttpFirewall defaultHttpFirewall() {
        return new DefaultHttpFirewall();
    }

    @Bean
    public CsvMapper csvMapper() {
        CsvMapper csvMapper = new CsvMapper();
        csvMapper.enable(ACCEPT_CASE_INSENSITIVE_ENUMS);
        csvMapper.enable(IGNORE_TRAILING_UNMAPPABLE);
        csvMapper.enable(TRIM_SPACES);
        csvMapper.enable(WRAP_AS_ARRAY);
        return csvMapper;
    }
}
