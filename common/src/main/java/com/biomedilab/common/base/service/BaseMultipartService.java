package com.biomedilab.common.base.service;

import org.springframework.web.multipart.MultipartFile;

public interface BaseMultipartService<T> extends SuperBaseService<T> {

    T create(T entity, MultipartFile multipartFile);

    T update(T oldEntity, T newEntity, MultipartFile multipartFile);
}
