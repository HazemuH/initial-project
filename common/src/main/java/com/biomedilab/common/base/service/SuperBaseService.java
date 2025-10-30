package com.biomedilab.common.base.service;

import com.biomedilab.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface SuperBaseService<T> {

    void delete(String id);

    Page<T> findAll(Criteria criteria, Pageable pageable);

    Optional<T> findById(String id);
}
