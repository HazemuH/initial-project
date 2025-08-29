package com.bmi.common.repository;

import java.util.List;

public interface BulkExecutor<T> {

    <S extends T> List<S> bulkSave(Iterable<S> entities);
}
