package com.biomedilab.common.exception;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
public class CompositeException extends RuntimeException {

    private static final long serialVersionUID = 7860363917567268719L;
    private final List<? extends Throwable> exceptions;

    public CompositeException(String message, Collection<? extends Throwable> exceptions) {
        super(message);
        this.exceptions = Collections.unmodifiableList(new ArrayList<>(exceptions));
    }

    public CompositeException(Collection<? extends Throwable> exceptions) {
        super(exceptions.size() + " exceptions occurred.");
        this.exceptions = Collections.unmodifiableList(new ArrayList<>(exceptions));
    }
}
