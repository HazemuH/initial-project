package com.biomedilab.common.specification.base;

import com.biomedilab.common.specification.executor.DefaultOperationExecutor;
import com.biomedilab.common.specification.executor.OperationExecutorWrapper;
import com.biomedilab.common.specification.operation.Operator;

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
