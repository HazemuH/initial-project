package com.bmi.common.specification.base;

import com.bmi.common.specification.executor.DefaultOperationExecutor;
import com.bmi.common.specification.executor.OperationExecutorWrapper;
import com.bmi.common.specification.operation.Operator;

public class NameSpecificationHelper {

    protected OperationExecutorWrapper operationExecutorWrapper;

    public NameSpecificationHelper() {
        operationExecutorWrapper = new OperationExecutorWrapper();
        fillDefaultLikeOperator();
    }

    private void fillDefaultLikeOperator() {
        operationExecutorWrapper.putEqualExecutor("name",
            DefaultOperationExecutor.<String>buildExecutor(Operator.LIKE, "name"));
    }
}
