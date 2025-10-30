package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Menu Entity
 * Represents hierarchical menu structure for UI navigation
 */
@Entity
@Table(name = "menus", indexes = {
    @Index(name = "idx_menu_parent_id", columnList = "parent_id"),
    @Index(name = "idx_menu_menu_path", columnList = "menu_path"),
    @Index(name = "idx_menu_order", columnList = "display_order"),
    @Index(name = "idx_menu_is_active", columnList = "is_active")
})
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Menu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "menu_name", length = 100, nullable = false)
    private String menuName;

    @Column(name = "menu_path", length = 200, unique = true)
    private String menuPath;

    @Column(name = "display_name", length = 200, nullable = false)
    private String displayName;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "icon", length = 100)
    private String icon;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "is_visible", nullable = false)
    private Boolean visible = true;

    @Column(name = "requires_authentication", nullable = false)
    private Boolean requiresAuthentication = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "fk_menu_parent"))
    @ToString.Exclude
    private Menu parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<Menu> children = new ArrayList<>();

    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MenuPermission> menuPermissions = new ArrayList<>();

    @Column(name = "menu_type", length = 50)
    @Enumerated(EnumType.STRING)
    private MenuType menuType = MenuType.MENU;

    @Column(name = "target", length = 50)
    private String target = "_self";

    @Column(name = "external_url")
    private String externalUrl;

    /**
     * Menu types
     */
    public enum MenuType {
        MENU,           // Regular menu item
        SUBMENU,        // Submenu container
        SEPARATOR,      // Visual separator
        HEADER,         // Section header
        ACTION          // Action button/link
    }

    /**
     * Check if menu has children
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    /**
     * Check if menu is root level (no parent)
     */
    public boolean isRoot() {
        return parent == null;
    }

    /**
     * Get menu level (0 for root, 1 for first level, etc.)
     */
    public int getLevel() {
        if (isRoot()) {
            return 0;
        }
        return parent.getLevel() + 1;
    }

    /**
     * Get full menu path including parent paths
     */
    public String getFullPath() {
        if (isRoot()) {
            return menuPath != null ? menuPath : "";
        }
        String parentPath = parent.getFullPath();
        if (parentPath.isEmpty()) {
            return menuPath != null ? menuPath : "";
        }
        return parentPath + "/" + (menuPath != null ? menuPath : "");
    }

    /**
     * Add child menu
     */
    public void addChild(Menu child) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(child);
        child.setParent(this);
    }

    /**
     * Remove child menu
     */
    public void removeChild(Menu child) {
        if (children != null) {
            children.remove(child);
            if (this.equals(child.getParent())) {
                child.setParent(null);
            }
        }
    }

    /**
     * Check if menu is accessible with given permissions
     */
    public boolean isAccessible(List<String> userPermissions) {
        if (!Boolean.TRUE.equals(active) || !Boolean.TRUE.equals(visible)) {
            return false;
        }
        
        if (!Boolean.TRUE.equals(requiresAuthentication)) {
            return true;
        }
        
        if (menuPermissions == null || menuPermissions.isEmpty()) {
            return true; // No specific permissions required
        }
        
        // Check if user has any of the required permissions
        return menuPermissions.stream()
            .anyMatch(mp -> mp.isRequired() && 
                          userPermissions.contains(mp.getPermission().getPermissionName()));
    }

    /**
     * Get menu name
     * 
     * @return the menu name
     */
    public String getMenuName() {
        return this.menuName;
    }
    
    /**
     * Get parent menu
     * 
     * @return parent menu
     */
    public Menu getParent() {
        return this.parent;
    }
    
    /**
     * Set parent menu
     * 
     * @param parent the parent menu
     */
    public void setParent(Menu parent) {
        this.parent = parent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Menu menu = (Menu) o;
        return Objects.equals(menuPath, menu.menuPath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), menuPath);
    }
} 