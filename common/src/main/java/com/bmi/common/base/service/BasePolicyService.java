package com.bmi.common.base.service;

public interface BasePolicyService<T> {

    T getPolicy();

    T update(T policy);
}
