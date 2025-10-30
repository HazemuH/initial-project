package com.biomedilab.common.exception;

import com.biomedilab.common.error.CommonErrorCode;

public class EmployeeNotFoundWithEmployeeIdException extends RuntimeExceptionWithErrorCode {

    private static final String CLAZZ_NAME = "Employee";

    private final String identificationNumber;

    public EmployeeNotFoundWithEmployeeIdException(String identificationNumber) {
        super("Employee with employee ID " + identificationNumber + " is not found",
            CommonErrorCode.EMPLOYEE_NOT_FOUND_WITH_EMPLOYEE_ID);
        this.identificationNumber = identificationNumber;
    }

    public String getClazzName() {
        return CLAZZ_NAME;
    }

    public String getIdentificationNumber() {
        return identificationNumber;
    }
}
