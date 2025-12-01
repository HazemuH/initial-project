package com.example.common.util;

@FunctionalInterface
public interface PredicateAction<T> {

    ConditionAction test(T object);

}
