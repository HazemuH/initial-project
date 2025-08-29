package com.bmi.common.base.listener;

import com.bmi.common.base.annotation.FileMetadataAttribute;
import com.bmi.common.base.entity.FileMetadata;
import com.bmi.common.helper.ContextLookUpHelper;
import com.bmi.common.io.FileService;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.data.mapping.PersistentEntity;
import org.springframework.data.mapping.PersistentProperty;
import org.springframework.data.mapping.PersistentPropertyAccessor;
import org.springframework.data.mapping.context.PersistentEntities;
import org.springframework.util.ClassUtils;

import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Stream;

public class FileMetadataListener {

    @PostLoad
    public void postLoad(Object target) {
        setFileMetadata(target);
    }

    @PostPersist
    public void postPersist(Object target) {
        setFileMetadata(target);
    }

    @PostUpdate
    public void postUpdate(Object target) {
        setFileMetadata(target);
    }

    private void setFileMetadata(Object target) {
        PersistentEntities entities = new PersistentEntities(Collections.singletonList(getJpaMappingContext()));
        PersistentEntity entity = entities.getPersistentEntity(target.getClass()).get();
        PersistentPropertyAccessor accessor = entity.getPropertyAccessor(target);
        FileMetadataAttribute fileMetadataAttribute = target.getClass().getAnnotation(FileMetadataAttribute.class);
        Stream.of(fileMetadataAttribute.names())
            .map(entity::getPersistentProperty)
            .forEach(property -> Optional.ofNullable(accessor.getProperty(property))
                .filter(object -> ClassUtils.isAssignableValue(FileMetadata.class, object))
                .map(FileMetadata.class::cast)
                .filter(fileMetadata -> fileMetadata.getPath() != null && fileMetadata.getFilename() != null)
                .ifPresent(fileMetadata ->
                    fileMetadata.setUrl(getFileService().preview(fileMetadata.getPath(), fileMetadata.getFilename()))
                )
            );
    }

    private FileService getFileService() {
        return (FileService) ContextLookUpHelper.getBean("fileService");
    }

    private JpaMetamodelMappingContext getJpaMappingContext() {
        return (JpaMetamodelMappingContext) ContextLookUpHelper.getBean("jpaMappingContext");
    }
}
