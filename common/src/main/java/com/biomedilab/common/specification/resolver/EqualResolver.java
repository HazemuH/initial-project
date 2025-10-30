package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.operation.Operator;

import jakarta.persistence.Id;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class EqualResolver implements OperatorResolver {

    @Override
    public Operator resolve(Field field) {
        Class<?> typeClass = field.getType();
        String type = typeClass.getName();
        if (String.class.getName().equals(type) && field.getAnnotation(Id.class) != null) {
            return Operator.EQUAL;
        } else if (String.class.getName().equals(type)) {
            return Operator.LIKE;
        } else if (typeClass.isEnum()) {
            return Operator.ENUM_EQUAL;
        } else if (boolean.class.getName().equals(type) || Boolean.class.getName().equals(type)) {
            return Operator.BOOLEAN_EQUAL;
        } else if (LocalDate.class.getName().equals(type)) {
            return Operator.LOCAL_DATE_EQUAL;
        } else if (LocalDateTime.class.getName().equals(type)) {
            return Operator.LOCAL_DATE_TIME_EQUAL;
        } else if (Double.class.getName().equals(type) || double.class.getName().equals(type) || Long.class.getName()
            .equals(type) || long.class.getName().equals(type) || Integer.class.getName().equals(type) || int.class
            .getName().equals(type) || Float.class.getName().equals(type) || float.class.getName().equals(type)
            || BigDecimal.class.getName().equals(type)) {
            return Operator.EQUAL;
        } else {
            throw new UnsupportedOperationException("Operator For Field " + field.getName() + " of type " + type);
        }
    }
}
