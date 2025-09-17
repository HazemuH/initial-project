package com.bmi.common.specification.resolver;

import com.bmi.common.specification.operation.Operator;

import java.lang.reflect.Field;

public interface OperatorResolver {

    Operator resolve(Field field);

}
