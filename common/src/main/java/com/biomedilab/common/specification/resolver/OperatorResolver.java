package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.operation.Operator;

import java.lang.reflect.Field;

public interface OperatorResolver {

    Operator resolve(Field field);

}
