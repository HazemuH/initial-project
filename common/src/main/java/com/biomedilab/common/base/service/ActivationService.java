package com.biomedilab.common.base.service;

import com.biomedilab.common.base.entity.BaseActivationEntity;

public interface ActivationService<T extends BaseActivationEntity> {

    T activate(String id);

    T deactivate(String id);

}
