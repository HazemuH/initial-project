package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.operation.Operator;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class GreaterThanEqualResolver implements OperatorResolver {

    @Override
    public Operator resolve(Field field) {
        String type = field.getType().getName();

        if (String.class.getName().equals(type)) {
            return Operator.STRING_GREATER_THAN_EQUAL;
        } else if (Double.class.getName().equals(type) || double.class.getName().equals(type)) {
            return Operator.DOUBLE_GREATER_THAN_EQUAL;
        } else if (LocalDate.class.getName().equals(type)) {
            return Operator.LOCAL_DATE_GREATER_THAN_EQUAL;
        } else if (LocalDateTime.class.getName().equals(type)) {
            return Operator.LOCAL_DATE_TIME_GREATER_THAN_EQUAL;
        } else if (BigDecimal.class.getName().equals(type)) {
            return Operator.BIGDECIMAL_GREATER_THAN_EQUAL;
        } else if (Integer.class.getName().equals(type) || int.class.getName().equals(type) || Long.class.getName()
            .equals(type) || long.class.getName().equals(type)) {
            return Operator.GREATER_THAN_EQUAL;
        } else {
            throw new UnsupportedOperationException(
                "Operator For Field " + field.getName() + " of type" + type);
        }
    }
}
