package com.bmi.common.repository;

import java.io.Serializable;
import java.util.function.Consumer;

public interface DirtyCheckingExecutor<T, ID extends Serializable> {

    T create(T entity);

    T createAndFlush(T entity);

    T update(T oldEntity, T newEntity, String... ignoreProperties);

    T updateAndFlush(T oldEntity, T newEntity, String... ignoreProperties);

    void remove(ID id);

    void remove(ID id, Consumer<T> actionBeforeDelete);

    void removeAndFlush(ID id);

    void removeAndFlush(ID id, Consumer<T> actionBeforeDelete);
}

