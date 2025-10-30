package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.annotation.QueryCriterion;
import com.biomedilab.common.specification.executor.DefaultOperationExecutor;
import com.biomedilab.common.specification.executor.OperationExecutor;
import com.biomedilab.common.specification.operation.Operator;
import com.biomedilab.common.specification.resolver.exception.ExtendedNoSuchFieldException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;

import java.lang.reflect.Field;
import java.util.Arrays;

public class OperationExecutorResolver implements BeanFactoryAware {

    private FieldResolver fieldResolver;

    private BeanFactory beanFactory;

    public void setFieldResolver(FieldResolver fieldResolver) {
        this.fieldResolver = fieldResolver;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    public OperationExecutor resolve(QueryCriterion criterion, OperatorResolver operatorResolver, Class<?> type)
        throws ExtendedNoSuchFieldException {
        if (DefaultOperationExecutor.class.equals(criterion.customExecutor())) {
            String[] path = getPath(criterion);
            String firstPath = path[0];
            Field field = fieldResolver.resolve(path, type);
            Operator operator =
                Operator.NONE.equals(criterion.operator()) ? operatorResolver.resolve(field) : criterion.operator();
            if (path.length >= 1) {
                String[] anotherPath = Arrays.copyOfRange(path, 1, path.length);
                return DefaultOperationExecutor.buildExecutor(operator, firstPath, anotherPath);
            } else {
                return DefaultOperationExecutor.buildExecutor(operator, firstPath);
            }
        } else {
            return resolveCustomExecutor(criterion.customExecutor());
        }
    }

    private OperationExecutor resolveCustomExecutor(Class<? extends OperationExecutor> customExecutorClazz) {
        return new OperationExecutor() {

            private OperationExecutor executor;

            @Override
            public Predicate execute(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value) {
                return getOperationExecutor().execute(root, query, builder, value);
            }

            private OperationExecutor getOperationExecutor() {
                if (executor != null) {
                    return executor;
                } else {
                    try {
                        executor = beanFactory.getBean(customExecutorClazz);
                        return executor;
                    } catch (BeansException bex) {
                        try {
                            executor = customExecutorClazz.getDeclaredConstructor().newInstance();
                            return executor;
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to instantiate " + customExecutorClazz.toString());
                        }
                    }
                }
            }
        };

    }

    private String[] getPath(QueryCriterion criterion) {
        String path = criterion.key();
        if (!"".equals(criterion.value())) {
            path = criterion.value();
        }
        return path.split("\\.");
    }
}
