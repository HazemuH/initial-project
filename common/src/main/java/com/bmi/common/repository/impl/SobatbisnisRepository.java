package com.bmi.common.repository.impl;

import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.exception.DataNotFoundException;
import com.bmi.common.repository.BulkExecutor;
import com.bmi.common.repository.DirtyCheckingExecutor;
import com.bmi.common.repository.SelectionExecutor;
import com.bmi.common.util.PreconditionUtil;
import org.apache.commons.lang.ArrayUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.core.EntityInformation;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.springframework.data.jpa.repository.query.QueryUtils.toOrders;

@NoRepositoryBean
@Transactional(readOnly = true)
public class SobatbisnisRepository<T, ID extends Serializable> extends SimpleJpaRepository<T, ID>
        implements DirtyCheckingExecutor<T, ID>, SelectionExecutor<T>, BulkExecutor<T> {

    protected EntityInformation<T, ID> entityInformation;
    protected EntityManager entityManager;

    public SobatbisnisRepository(
            JpaEntityInformation<T, ID> entityInformation,
            EntityManager entityManager
    ) {
        super(entityInformation, entityManager);
        this.entityInformation = entityInformation;
        this.entityManager = entityManager;
    }

    private static Long executeCountQuery(TypedQuery<Long> query) {

        Assert.notNull(query, "TypedQuery must not be null!");

        List<Long> totals = query.getResultList();
        long total = 0L;

        for (Long element : totals) {
            total += element == null ? 0 : element;
        }

        return total;
    }

    @Transactional
    @Override
    public T create(T entity) {
        return this.create(entity, this::save);
    }

    @Transactional
    @Override
    public T createAndFlush(T entity) {
        return this.create(entity, this::saveAndFlush);
    }

    @Transactional
    @Override
    public T update(T oldEntity, T newEntity, String... ignoreProperties) {
        return this.update(oldEntity, newEntity, this::save, ignoreProperties);
    }

    @Transactional
    @Override
    public T updateAndFlush(T oldEntity, T newEntity, String... ignoreProperties) {
        return this.update(oldEntity, newEntity, this::saveAndFlush, ignoreProperties);
    }

    @Transactional
    @Override
    public void remove(ID id) {
        this.remove(id, null);
    }

    @Transactional
    @Override
    public void remove(ID id, Consumer<T> actionBeforeDelete) {
        T deletedEntity = this.findById(id).orElseThrow(() -> new DataNotFoundException(getDomainClass()));
        if (actionBeforeDelete != null) {
            actionBeforeDelete.accept(deletedEntity);
        }
        this.delete(deletedEntity);
    }

    @Transactional
    @Override
    public void removeAndFlush(ID id) {
        this.remove(id);
        this.flush();
    }

    @Transactional
    @Override
    public void removeAndFlush(ID id, Consumer<T> actionBeforeDelete) {
        this.remove(id, actionBeforeDelete);
        this.flush();
    }

    @Override
    public Page<Tuple> findAll(Specification<T> spec, Pageable pageable,
                               Function<Root<T>, Selection<?>[]> rootSelectionFunction) {

        Sort sort = pageable == null ? null : pageable.getSort();
        TypedQuery<Tuple> query = getSelectionQuery(spec, getDomainClass(), sort, rootSelectionFunction);
        return pageable == null
            ? new PageImpl<>(query.getResultList())
            : readSelectionPage(query, getDomainClass(), pageable, spec);
    }

    @Override
    public List<Tuple> findAll(Specification<T> spec, Function<Root<T>, Selection<?>[]> rootSelectionFunction) {
        return getSelectionQuery(spec, getDomainClass(), null, rootSelectionFunction).getResultList();
    }

    @Override
    public <S extends T> List<S> bulkSave(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        if (entities == null) {
            return result;
        }

        for (S entity : entities) {
            result.add(persistOrMerge(entity));
        }
        entityManager.flush();
        entityManager.clear();
        return result;
    }

    private <S extends T> S persistOrMerge(S entity) {
        if (entityInformation.isNew(entity)) {
            entityManager.persist(entity);
            return entity;
        } else {
            return entityManager.merge(entity);
        }
    }

    private T create(T entity, Function<T, T> action) {
        ID id = this.entityInformation.getId(entity);
        if (id != null && findById(id).isPresent()) {
            throw new ApplicationException(CommonErrorCode.DATA_ACCESS,
                    "can not create entity, because id " + id + " exists");
        }
        return action.apply(entity);
    }

    private T update(T oldEntity, T newEntity, Function<T, T> action, String... ignoreProperties) {
        PreconditionUtil.assertNotNull(oldEntity, getDomainClass());
        BeanUtils.copyProperties(newEntity, oldEntity,
                (String[]) ArrayUtils.addAll(ignoreProperties, new String[] { "id" }));
        return action.apply(oldEntity);
    }

    private <S extends T> Page<Tuple> readSelectionPage(TypedQuery<Tuple> query, final Class<S> domainClass,
                                                        Pageable pageable, final Specification<S> spec) {

        query.setFirstResult(Long.valueOf(pageable.getOffset()).intValue());
        query.setMaxResults(pageable.getPageSize());
        return PageableExecutionUtils
            .getPage(query.getResultList(), pageable, () -> executeCountQuery(getCountQuery(spec, domainClass)));
    }

    protected <S extends T> TypedQuery<Tuple> getSelectionQuery(Specification<S> spec, Class<S> domainClass,
                                                                Sort sort, Function<Root<S>, Selection<?>[]> selectionFunction) {

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();

        Root<S> root = applySpecificationToCriteria(spec, domainClass, query);
        Selection<?>[] selections = selectionFunction.apply(root);
        query.select(builder.tuple(selections));

        if (sort != null) {
            query.orderBy(toOrders(sort, root, builder));
        }

        return entityManager.createQuery(query);
    }

    private <S, U extends T> Root<U> applySpecificationToCriteria(Specification<U> spec, Class<U> domainClass,
                                                                  CriteriaQuery<S> query) {

        Assert.notNull(domainClass, "Domain class must not be null!");
        Assert.notNull(query, "CriteriaQuery must not be null!");

        Root<U> root = query.from(domainClass);

        if (spec == null) {
            return root;
        }

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        Predicate predicate = spec.toPredicate(root, query, builder);

        if (predicate != null) {
            query.where(predicate);
        }

        return root;
    }

}
