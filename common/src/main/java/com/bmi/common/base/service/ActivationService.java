package com.bmi.common.base.service;

import com.bmi.common.base.entity.BaseActivationEntity;

public interface ActivationService<T extends BaseActivationEntity> {

    T activate(String id);

    T deactivate(String id);

}
