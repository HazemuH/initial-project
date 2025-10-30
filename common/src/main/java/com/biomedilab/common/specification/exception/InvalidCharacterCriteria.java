package com.biomedilab.common.specification.exception;

public class InvalidCharacterCriteria extends RuntimeException {

    private static final long serialVersionUID = -8545975929269107566L;

    public InvalidCharacterCriteria() {
        super("Invalid Character in Criteria");
    }
}
