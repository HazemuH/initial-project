package com.biomedilab.common.error.message.impl;

import com.biomedilab.common.enums.ApprovalStatus;
import com.biomedilab.common.error.message.MessageSourceService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Optional;

public class MessageSourceServiceImpl implements MessageSourceService {

    private static final String ENTITY_FORMAT = "biomedilab.entity.%s";
    private static final String APPROVAL_STATUS_FORMAT = "biomedilab.approvalStatus.%s";
    private static final String ENTITY_DEFAULT = "Data";

    private final MessageSource messageSource;

    public MessageSourceServiceImpl(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public String getLocalizedEntityName(Class<?> clazz) {
        String clazzName = Optional.ofNullable(clazz).map(Class::getSimpleName).orElse("");
        return getLocalizedEntityNameByClassName(clazzName);
    }

    @Override
    public String getLocalizedEntityNameByClassName(String clazzName) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(String.format(ENTITY_FORMAT, clazzName), null, ENTITY_DEFAULT, locale);
    }

    @Override
    public String getLocalizedApprovalStatus(ApprovalStatus approvalStatus) {
        Locale locale = LocaleContextHolder.getLocale();
        String approvalStatusName = approvalStatus.name();
        return messageSource
            .getMessage(String.format(APPROVAL_STATUS_FORMAT, approvalStatus), null, approvalStatusName, locale);
    }

    @Override
    public String getLocalizedErrorMessage(final String key, Object[] args, Locale locale) {
        return messageSource.getMessage(key, args, locale);
    }

    @Override
    public String getLocalizedErrorMessage(final String key, Object[] args) {
        Locale locale = LocaleContextHolder.getLocale();
        return this.getLocalizedErrorMessage(key, args, locale);
    }

    @Override
    public String getLocalizedErrorMessage(final String key) {
        return this.getLocalizedErrorMessage(key, (Object[]) null);
    }

    @Override
    public String getLocalizedErrorMessage(final String key, final String defaultMessage) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, defaultMessage, locale);
    }
}
