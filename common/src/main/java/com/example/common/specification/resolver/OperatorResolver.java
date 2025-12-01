package com.example.common.specification.resolver;

import com.example.common.specification.operation.Operator;

import java.lang.reflect.Field;

public interface OperatorResolver {

    Operator resolve(Field field);

}
