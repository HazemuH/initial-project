package com.example.common.specification.base;

import com.example.common.specification.executor.DefaultOperationExecutor;
import com.example.common.specification.executor.OperationExecutorWrapper;
import com.example.common.specification.operation.Operator;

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
