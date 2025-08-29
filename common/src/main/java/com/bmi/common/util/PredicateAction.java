package com.bmi.common.util;

@FunctionalInterface
public interface PredicateAction<T> {

    ConditionAction test(T object);

}
