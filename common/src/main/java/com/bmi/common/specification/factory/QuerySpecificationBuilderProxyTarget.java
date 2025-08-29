package com.bmi.common.specification.factory;

import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.bmi.common.specification.executor.OperationExecutorWrapper;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.lang.reflect.Method;

class QuerySpecificationBuilderProxyTarget {

    private OperationExecutorWrapper operationExecutorWrapper = new OperationExecutorWrapper();

    QuerySpecificationBuilderProxyTarget(OperationExecutorWrapper operationExecutorWrapper) {
        this.operationExecutorWrapper = operationExecutorWrapper;
    }

    Object invoke(Object proxy, Method method, Object[] args) {
        if ("getDescription".equals(method.getName())) {
            return operationExecutorWrapper.getDescription();
        } else if (isDefaultMethod(method, "searchEqual")) {
            return operationExecutorWrapper
                .executeEqualOperation((Root<?>) args[0], (CriteriaQuery<?>) args[1], (CriteriaBuilder) args[2],
                    (SingleCriterion) args[3]);
        } else if (isDefaultMethod(method, "searchLessThanOrEqualTo")) {
            return operationExecutorWrapper
                .executeLessThanOperation((Root<?>) args[0], (CriteriaQuery<?>) args[1], (CriteriaBuilder) args[2],
                    (SingleCriterion) args[3]);
        } else if (isDefaultMethod(method, "searchGreaterThanOrEqualTo")) {
            return operationExecutorWrapper
                .executeGreaterThanOperation((Root<?>) args[0], (CriteriaQuery<?>) args[1], (CriteriaBuilder) args[2],
                    (SingleCriterion) args[3]);
        } else if (method.getName().contains("build") && args.length == 1 && SingleCriterion.class
            .equals(args[0].getClass())) {
            SingleCriterion criterion = (SingleCriterion) args[0];

            return new Specification<Object>() {
                @Override
                public Predicate toPredicate(Root<Object> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
                    switch (criterion.getOperation()) {
                    case EQUAL:
                        return operationExecutorWrapper.executeEqualOperation(root, query, builder, criterion);
                    case GREATER_THAN_OR_EQUAL:
                        return operationExecutorWrapper.executeGreaterThanOperation(root, query, builder, criterion);
                    case LESS_THAN_OR_EQUAL:
                        return operationExecutorWrapper.executeLessThanOperation(root, query, builder, criterion);
                    default:
                        throw new ApplicationException(CommonErrorCode.INVALID_SEARCH_CRITERIA,
                            "Invalid Search Criterion");
                    }
                }
            };
        } else {
            throw new UnsupportedOperationException();
        }
    }

    private boolean isDefaultMethod(Method method, String name) {
        Class<?>[] parametersTypes = method.getParameterTypes();
        return parametersTypes.length == 4 && Root.class.equals(parametersTypes[0]) && CriteriaQuery.class
            .equals(parametersTypes[1]) && CriteriaBuilder.class.equals(parametersTypes[2]) && SingleCriterion.class
            .equals(parametersTypes[3]) && Predicate.class.equals(method.getReturnType()) && name
            .equals(method.getName());

    }

}
