package com.bmi.common.helper;

import com.bmi.common.base.entity.Contents;

import java.util.Collection;

public final class ContentsAssembler {

    private ContentsAssembler() {
        // should not be instantiate
    }

    public static <T> Contents<T> toContents(Collection<T> object) {
        return new Contents<>(object);
    }
}
