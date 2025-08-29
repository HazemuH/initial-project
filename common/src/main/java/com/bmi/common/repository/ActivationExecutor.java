package com.bmi.common.repository;

import com.bmi.common.base.entity.BaseActivationEntity;

import java.io.Serializable;

public interface ActivationExecutor<T extends BaseActivationEntity, ID extends Serializable>
    extends DirtyCheckingExecutor<T, ID> {

    T activate(ID id);

    T deactivate(ID id);

}
