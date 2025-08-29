package com.bmi.common.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import java.util.function.Function;

public interface SelectionExecutor<T> {

    List<Tuple> findAll(Specification<T> spec, Function<Root<T>, Selection<?>[]> selectionFunction);

    Page<Tuple> findAll(Specification<T> spec, Pageable pageable,
                        Function<Root<T>, Selection<?>[]> selectionFunction);

}
