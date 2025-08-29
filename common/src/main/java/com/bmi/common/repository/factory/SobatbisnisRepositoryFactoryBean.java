package com.bmi.common.repository.factory;

import com.bmi.common.repository.ActivationExecutor;
import com.bmi.common.repository.impl.ActivationRepository;
import com.bmi.common.repository.impl.SobatbisnisRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactoryBean;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.RepositoryMetadata;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;

import jakarta.persistence.EntityManager;
import java.io.Serializable;

public class SobatbisnisRepositoryFactoryBean<T extends JpaRepository<S, ID>, S, ID extends Serializable>
    extends JpaRepositoryFactoryBean<T, S, ID> {

    public SobatbisnisRepositoryFactoryBean(Class<? extends T> repositoryInterface) {
        super(repositoryInterface);
    }

    @Override
    protected RepositoryFactorySupport createRepositoryFactory(EntityManager entityManager) {
        return new SobatbisnisRepositoryFactory(entityManager);
    }

    private static final class SobatbisnisRepositoryFactory extends JpaRepositoryFactory {

        SobatbisnisRepositoryFactory(EntityManager entityManager) {
            super(entityManager);
        }

        @Override
        protected Class<?> getRepositoryBaseClass(RepositoryMetadata metadata) {
            if (isActivationExecutor(metadata.getRepositoryInterface())) {
                return ActivationRepository.class;
            } else {
                return SobatbisnisRepository.class;
            }
        }

        @SuppressWarnings({ "unchecked", "rawtypes" })
        @Override
        protected SimpleJpaRepository<?, ?> getTargetRepository(
            RepositoryInformation information, EntityManager entityManager) {
            JpaEntityInformation<?, Serializable> entityInformation = getEntityInformation(information.getDomainType());
            if (isActivationExecutor(information.getRepositoryInterface())) {
                return new ActivationRepository(entityInformation, entityManager);
            } else {
                return new SobatbisnisRepository(entityInformation, entityManager);
            }
        }

        private boolean isActivationExecutor(Class<?> repositoryInterface) {
            return ActivationExecutor.class.isAssignableFrom(repositoryInterface);
        }

    }

}
