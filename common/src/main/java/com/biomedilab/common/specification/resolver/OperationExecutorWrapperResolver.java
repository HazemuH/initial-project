package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.annotation.QueryCriteria;
import com.biomedilab.common.specification.annotation.QueryCriterion;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.executor.OperationExecutor;
import com.biomedilab.common.specification.executor.OperationExecutorWrapper;
import com.biomedilab.common.specification.resolver.exception.ExtendedNoSuchFieldException;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class OperationExecutorWrapperResolver {

    private final OperatorResolver equalResolver;
    private final OperatorResolver lessThanEqualResolver;
    private final OperatorResolver greaterThanEqualResolver;
    private final OperationExecutorResolver operationExecutorResolver;

    public OperationExecutorWrapperResolver(OperatorResolver equalResolver, OperatorResolver lessThanEqualResolver,
        OperatorResolver greaterThanEqualResolver, OperationExecutorResolver operationExecutorResolver) {
        this.equalResolver = equalResolver;
        this.lessThanEqualResolver = lessThanEqualResolver;
        this.greaterThanEqualResolver = greaterThanEqualResolver;
        this.operationExecutorResolver = operationExecutorResolver;
    }

    public OperationExecutorWrapper resolve(Class<?> type) {
        OperationExecutorWrapper operationExecutorWrapper = new OperationExecutorWrapper();
        try {
            this.populate(operationExecutorWrapper, type);
            return operationExecutorWrapper;
        } catch (ExtendedNoSuchFieldException e) {
            throw new IllegalArgumentException(String.format(
                "Failed to initialize bean caused by invalid Mapping Field "
                    + "Search Criterion for path %s for entity %s in specification builder %s",
                StringUtils.arrayToDelimitedString(e.getPath(), "."), e.getClazz(), type.getSimpleName()));
        }
    }

    private void populate(OperationExecutorWrapper executorWrapper, Class<?> type) throws ExtendedNoSuchFieldException {
        Class<?> entityClass = this.getEntityClass(type, Collections.emptyMap());
        List<Method> methods = this.getMethods(type);
        for (Method method : methods) {
            QueryCriteria criteria = AnnotationUtils.findAnnotation(method, QueryCriteria.class);
            if (criteria == null) {
                continue;
            }
            if (isDefaultMethod(method, "searchEqual")) {

                this.putCriteria(entityClass, criteria, equalResolver, executorWrapper::putEqualExecutor);

            } else if (isDefaultMethod(method, "searchLessThanOrEqualTo")) {

                this.putCriteria(entityClass, criteria, lessThanEqualResolver, executorWrapper::putLessThanExecutor);

            } else if (isDefaultMethod(method, "searchGreaterThanOrEqualTo")) {

                this.putCriteria(entityClass, criteria, greaterThanEqualResolver,
                    executorWrapper::putGreaterThanExecutor);
            }
        }
    }

    private Class<?> getEntityClass(Class<?> childClass, Map<TypeVariable<?>, Type> childTypeByTypeVariable) {
        ParameterizedType parentParameterizedType = (ParameterizedType) childClass.getGenericInterfaces()[0];
        Type[] parentTypes = Stream.of(parentParameterizedType.getActualTypeArguments())
            .map(type -> {
                if (type instanceof TypeVariable<?>) {
                    TypeVariable<?> typeVariable = (TypeVariable<?>) type;
                    type = Optional.ofNullable(childTypeByTypeVariable.get(type))
                        .orElseGet(() -> typeVariable.getBounds()[0]);
                }
                if (type instanceof ParameterizedType) {
                    type = ((ParameterizedType) type).getRawType();
                }
                return (Class<?>) type;
            })
            .toArray(Class<?>[]::new);
        Class<?> parentClass = (Class<?>) parentParameterizedType.getRawType();
        if (EntitySpecificationBuilder.class.equals(parentClass)) {
            return (Class<?>) parentTypes[0];
        }
        TypeVariable<?>[] parentTypeVariables = parentClass.getTypeParameters();
        return getEntityClass(parentClass, IntStream.range(0, parentTypeVariables.length).boxed()
            .collect(Collectors.toMap(index -> parentTypeVariables[index], index -> parentTypes[index]))
        );
    }

    private List<Method> getMethods(Class<?> type) {
        Class<?>[] interfaces = type.getInterfaces();

        if (type.getInterfaces().length > 0) {

            List<Method> declaredMethods = Arrays.stream(interfaces).map(this::getMethods).flatMap(List::stream)
                .filter(method -> method.getAnnotation(QueryCriteria.class) != null).collect(Collectors.toList());

            declaredMethods.addAll(Arrays.asList(type.getDeclaredMethods()));

            return declaredMethods;
        } else {
            return Arrays.asList(type.getDeclaredMethods());
        }
    }

    private boolean isDefaultMethod(Method method, String name) {
        Class<?>[] parametersTypes = method.getParameterTypes();
        return parametersTypes.length == 4 && Root.class.equals(parametersTypes[0]) && CriteriaQuery.class
            .equals(parametersTypes[1]) && CriteriaBuilder.class.equals(parametersTypes[2]) && SingleCriterion.class
            .equals(parametersTypes[3]) && Predicate.class.equals(method.getReturnType()) && name
            .equals(method.getName());

    }

    private void putCriteria(Class<?> type, QueryCriteria criteria, OperatorResolver operatorResolver,
        BiConsumer<String, OperationExecutor> wrapper) throws ExtendedNoSuchFieldException {
        for (QueryCriterion criterion : criteria.value()) {
            OperationExecutor operationExecutor = operationExecutorResolver.resolve(criterion, operatorResolver, type);
            wrapper.accept(criterion.key(), operationExecutor);
        }
    }

}
