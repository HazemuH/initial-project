package com.biomedilab.common.specification.operation;

public enum Operator {
    EQUAL(new EqualOperation()),
    BOOLEAN_EQUAL(new BooleanEqualOperation()),
    LIKE(new LikeOperation()),
    LESS_THAN_EQUAL(new LessThanEqualOperation()),
    GREATER_THAN_EQUAL(new GreaterThanEqualOperation()),
    IN_LIST_OF_STRING(new InListOfString()),
    IN_LIST_OF_LONG(new InListOfLong()),
    IN_LIST_OF_LOCAL_DATE(new InListOfLocalDate()),
    IS_NOT_NULL(new IsNotNullOperation()),
    IS_NULL(new IsNullOperation()),
    DATE_EQUAL(new DateEqual()),
    DATE_GREATER_THAN_EQUAL(new DateGreaterThanEqual()),
    DATE_LESS_THAN_EQUAL(new DateLessThanEqual()),
    ENUM_EQUAL(new EnumEqualOperation()),
    BIGDECIMAL_GREATER_THAN_EQUAL(new BigDecimalGreaterThanEqualOperation()),
    BIGDECIMAL_LESS_THAN_EQUAL(new BigDecimalLessThanEqualOperation()),
    DOUBLE_GREATER_THAN_EQUAL(new DoubleGreaterThanEqualOperation()),
    DOUBLE_LESS_THAN_EQUAL(new DoubleLessThanEqualOperation()),
    STRING_LESS_THAN_EQUAL(new StringLessThanEqualOperation()),
    STRING_GREATER_THAN_EQUAL(new StringGreaterThanEqualOperation()),
    LOCAL_DATE_GREATER_THAN_EQUAL(new LocalDateGreaterThanEqualOperation()),
    LOCAL_DATE_LESS_THAN_EQUAL(new LocalDateLessThanEqualOperation()),
    LOCAL_DATE_EQUAL(new LocalDateEqualOperation()),
    LOCAL_DATE_TIME_GREATER_THAN_EQUAL(new LocalDateTimeGreaterThanEqualOperation()),
    LOCAL_DATE_TIME_LESS_THAN_EQUAL(new LocalDateTimeLessThanEqualOperation()),
    LOCAL_DATE_TIME_EQUAL(new LocalDateTimeEqualOperation()),
    NONE(new PlaceholderOperation());

    private final Operation value;

    Operator(Operation value) {
        this.value = value;
    }

    public Operation value() {
        return value;
    }
}