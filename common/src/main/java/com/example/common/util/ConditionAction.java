package com.example.common.util;

@FunctionalInterface
public interface ConditionAction {

    void then(SuccessAction successAction);

    @FunctionalInterface
    interface SuccessAction {

        void apply();
    }
}
