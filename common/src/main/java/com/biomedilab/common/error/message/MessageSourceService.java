package com.biomedilab.common.error.message;

import com.biomedilab.common.enums.ApprovalStatus;

import java.util.Locale;

public interface MessageSourceService {

    String getLocalizedEntityName(Class<?> clazz);

    String getLocalizedEntityNameByClassName(String clazzName);

    String getLocalizedApprovalStatus(ApprovalStatus approvalStatus);

    String getLocalizedErrorMessage(final String key, Object[] args, Locale locale);

    String getLocalizedErrorMessage(final String key, Object[] args);

    String getLocalizedErrorMessage(final String key, final String defaultMessage);

    String getLocalizedErrorMessage(final String key);

}
