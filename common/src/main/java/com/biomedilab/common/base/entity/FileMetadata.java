package com.biomedilab.common.base.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Transient;
import java.io.Serializable;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Embeddable
public class FileMetadata implements Serializable {

    private static final long serialVersionUID = 1962042912423195489L;

    @Column
    protected String filename;

    @Column
    protected String path;

    @Transient
    protected String url;

    // Dummy field used as a workaround for hibernate embeddable behavior
    @Formula("0")
    protected Integer index;

}
