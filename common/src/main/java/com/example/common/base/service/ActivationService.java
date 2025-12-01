package com.example.common.base.service;

import com.example.common.base.entity.BaseActivationEntity;

public interface ActivationService<T extends BaseActivationEntity> {

    T activate(String id);

    T deactivate(String id);

}
