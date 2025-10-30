package com.biomedilab.common.util;

import java.util.function.Predicate;

public abstract class PredicateUtils {

    public static <T> Predicate<T> nullIsTruePredicate(Predicate<T> predicate) {
        return (o) -> predicate == null || predicate.test(o);
    }

    public static <T> Predicate<T> andPredicate(Predicate<T> predicate1, Predicate<T> predicate2) {
        return (o) -> predicate1.test(o) && predicate2.test(o);
    }

    public static <T> PredicateAction<T> wrapAction(Predicate<T> predicate) {
        return (o) -> {
            if (predicate.test(o)) {
                return ConditionAction.SuccessAction::apply;
            } else {
                return successAction -> {

                };
            }
        };
    }
}
