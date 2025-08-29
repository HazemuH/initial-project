package com.bmi.common.repository.impl;

import com.bmi.common.base.entity.BaseActivationEntity;
import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.repository.ActivationExecutor;
import com.bmi.common.util.PreconditionUtil;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.time.LocalDate;

@NoRepositoryBean
@Transactional(readOnly = true)
public class ActivationRepository<T extends BaseActivationEntity, ID extends Serializable>
    extends SobatbisnisRepository<T, ID> implements ActivationExecutor<T, ID> {

    public ActivationRepository(JpaEntityInformation<T, ID> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
    }

    @Transactional
    @Override
    public T activate(ID id) {
        T entity = findById(id).orElse(null);
        PreconditionUtil.assertNotNull(entity,
            "can not activate " + entity.getClass().getSimpleName() + ", because id " + id + " does not exist");
        PreconditionUtil.assertTrue(!entity.isActive(), CommonErrorCode.ALREADY_ACTIVE,
            entity.getClass().getSimpleName() + " already active : " + id);
        entity.setActive(true);
        entity.setActivatedDate(LocalDate.now());
        return save(entity);
    }

    @Transactional
    @Override
    public T deactivate(ID id) {
        T entity = findById(id).orElse(null);
        PreconditionUtil.assertNotNull(entity,
            "can not deactivate " + entity.getClass().getSimpleName() + ", because id " + id + " does not exist");
        PreconditionUtil.assertTrue(entity.isActive(), CommonErrorCode.ALREADY_INACTIVE,
            entity.getClass().getSimpleName() + " already inactive : " + id);
        entity.setActive(false);
        entity.setDeactivatedDate(LocalDate.now());
        return save(entity);
    }
}

