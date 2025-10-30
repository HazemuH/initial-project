package com.biomedilab.common.base.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collection;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Contents<T> {

    private Collection<T> content;
}
