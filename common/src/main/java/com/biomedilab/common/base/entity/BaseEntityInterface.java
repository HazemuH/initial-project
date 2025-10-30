package com.biomedilab.common.base.entity;

import java.time.LocalDateTime;

public interface BaseEntityInterface {

    void setId(String id);

    String getId();

    void setCreatedAt(LocalDateTime createdAt);

    LocalDateTime getCreatedAt();

    void setCreatedBy(String createdBy);

    String getCreatedBy();

    void setUpdatedAt(LocalDateTime updatedAt);

    LocalDateTime getUpdatedAt();

    void setUpdatedBy(String updatedBy);

    String getUpdatedBy();
}
