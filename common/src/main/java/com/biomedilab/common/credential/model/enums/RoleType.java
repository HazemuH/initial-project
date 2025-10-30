package com.biomedilab.common.credential.model.enums;

public enum RoleType {

    /**
     * Authoritative role, have access to all menu.
     * Cannot be deleted / edited.
     */
    ADMIN(true),

    /**
     * Default role type for all user, such as Employee Self Service.
     * Cannot be deleted / edited / manually assigned.
     */
    DEFAULT(false),

    /**
     * Additional role for user, such as Manager Self Service.
     * Cannot be deleted / edited / manually assigned.
     */
    ADDITIONAL(false),

    /**
     * User defined role.
     */
    OTHERS(true);

    private final boolean showable;

    RoleType(boolean showable) {
        this.showable = showable;
    }

    public boolean isShowable() {
        return showable;
    }
}
