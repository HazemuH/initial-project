package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.Permission;
import com.biomedilab.gateway.rbac.dto.PermissionSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.biomedilab.gateway.auth.repository.projection.IdCountProjection;

/**
 * Repository for permission-related database operations
 */
@Repository
public interface PermissionRepository extends 
    JpaRepository<Permission, String>, 
    JpaSpecificationExecutor<Permission> {
    
    /**
     * Find permission by permission name
     * 
     * @param permissionName permission name to search for
     * @return optional permission
     */
    Optional<Permission> findByPermissionName(String permissionName);
    
    /**
     * Find permission by permission name (case-insensitive)
     * 
     * @param permissionName permission name to search for
     * @return optional permission
     */
    Optional<Permission> findByPermissionNameIgnoreCase(String permissionName);
    
    /**
     * Find all active permissions
     * 
     * @return list of active permissions
     */
    List<Permission> findByActiveTrue();
    
    /**
     * Find permissions by resource type
     * 
     * @param resourceType resource type to search for
     * @return list of permissions
     */
    List<Permission> findByResourceType(Permission.ResourceType resourceType);
    
    /**
     * Find permissions by action
     * 
     * @param action action to search for
     * @return list of permissions
     */
    List<Permission> findByAction(Permission.Action action);
    
    /**
     * Find permissions by HTTP method
     * 
     * @param httpMethod HTTP method to search for
     * @return list of permissions
     */
    List<Permission> findByHttpMethod(Permission.HttpMethod httpMethod);
    
    /**
     * Find permissions by resource path
     * 
     * @param resourcePath resource path to search for
     * @return list of permissions
     */
    List<Permission> findByResourcePath(String resourcePath);
    
    /**
     * Find permissions by resource path containing
     * 
     * @param resourcePath partial resource path
     * @return list of permissions
     */
    List<Permission> findByResourcePathContaining(String resourcePath);
    
    /**
     * Find permissions by resource type and action
     * 
     * @param resourceType resource type
     * @param action action
     * @return list of permissions
     */
    List<Permission> findByResourceTypeAndAction(Permission.ResourceType resourceType, Permission.Action action);
    
    /**
     * Find permissions by resource type and HTTP method
     * 
     * @param resourceType resource type
     * @param httpMethod HTTP method
     * @return list of permissions
     */
    List<Permission> findByResourceTypeAndHttpMethod(Permission.ResourceType resourceType, Permission.HttpMethod httpMethod);
    
    /**
     * Find permissions by resource path and HTTP method
     * 
     * @param resourcePath resource path
     * @param httpMethod HTTP method
     * @return list of permissions
     */
    List<Permission> findByResourcePathAndHttpMethod(String resourcePath, Permission.HttpMethod httpMethod);
    
    /**
     * Check if permission exists by permission name
     * 
     * @param permissionName permission name to check
     * @return true if permission exists
     */
    boolean existsByPermissionName(String permissionName);
    
    /**
     * Check if permission exists by permission name (case-insensitive)
     * 
     * @param permissionName permission name to check
     * @return true if permission exists
     */
    boolean existsByPermissionNameIgnoreCase(String permissionName);
    
    /**
     * Find permissions by partial permission name match
     * 
     * @param permissionName partial permission name
     * @return list of matching permissions
     */
    List<Permission> findByPermissionNameContainingIgnoreCase(String permissionName);
    
    /**
     * Find permissions by description containing text
     * 
     * @param description partial description text
     * @return list of matching permissions
     */
    List<Permission> findByPermissionDescriptionContainingIgnoreCase(String description);
    
    /**
     * Count permissions by resource type
     * 
     * @param resourceType resource type
     * @return count of permissions
     */
    long countByResourceType(Permission.ResourceType resourceType);
    
    /**
     * Count permissions by action
     * 
     * @param action action
     * @return count of permissions
     */
    long countByAction(Permission.Action action);
    
    /**
     * Find permissions that are not assigned to any roles
     * 
     * @return list of unassigned permissions
     */
    @Query("SELECT p FROM Permission p WHERE p.id NOT IN (SELECT DISTINCT rp.permission.id FROM RolePermission rp)")
    List<Permission> findUnassignedPermissions();
    
    /**
     * Find permissions assigned to a specific role
     * 
     * @param roleId role ID
     * @return list of permissions assigned to the role
     */
    @Query("SELECT p FROM Permission p JOIN RolePermission rp ON p.id = rp.permission.id WHERE rp.role.id = :roleId")
    List<Permission> findPermissionsByRole_Id(@Param("roleId") String roleId);
    
    /**
     * Count permissions assigned to a specific role
     * 
     * @param roleId role ID
     * @return count of permissions assigned to the role
     */
    @Query("SELECT COUNT(p.id) FROM Permission p JOIN p.rolePermissions rp WHERE rp.role.id = :roleId")
    long countPermissionsByRoleId(@Param("roleId") String roleId);
    
    /**
     * Find permissions by multiple IDs
     * 
     * @param permissionIds set of permission IDs
     * @return list of permissions
     */
    List<Permission> findByIdIn(Set<String> permissionIds);
    
    /**
     * Find permission summaries (projection)
     */
    @Query("SELECT new com.biomedilab.gateway.rbac.dto.PermissionSummaryDto(p.id, p.permissionName, p.permissionDescription, p.resourceType, p.httpMethod, p.resourcePath, p.action, p.active, COUNT(rp.role.id)) "
        + "FROM Permission p LEFT JOIN p.rolePermissions rp "
        + "WHERE p.active = true "
        + "GROUP BY p.id, p.permissionName, p.permissionDescription, p.resourceType, p.httpMethod, p.resourcePath, p.action, p.active "
        + "ORDER BY p.permissionName")
    List<PermissionSummaryDto> findPermissionSummaries();

    /**
     * Find permission summaries (projection) pageable
     */
    @Query(value = "SELECT new com.biomedilab.gateway.rbac.dto.PermissionSummaryDto(p.id, p.permissionName, p.permissionDescription, p.resourceType, p.httpMethod, p.resourcePath, p.action, p.active, COUNT(rp.role.id)) "
        + "FROM Permission p LEFT JOIN p.rolePermissions rp "
        + "WHERE p.active = true "
        + "GROUP BY p.id, p.permissionName, p.permissionDescription, p.resourceType, p.httpMethod, p.resourcePath, p.action, p.active",
        countQuery = "SELECT COUNT(p) FROM Permission p WHERE p.active = true")
    Page<PermissionSummaryDto> findPermissionSummaries(Pageable pageable);

    /**
     * Batch count permissions per role IDs
     */
    @Query("SELECT rp.role.id as id, COUNT(rp.permission.id) as count FROM RolePermission rp WHERE rp.role.id IN :roleIds GROUP BY rp.role.id")
    List<IdCountProjection> countPermissionsByRoleIds(@Param("roleIds") Set<String> roleIds);

    /**
     * Batch count roles per permission IDs
     */
    @Query("SELECT rp.permission.id as id, COUNT(rp.role.id) as count FROM RolePermission rp WHERE rp.permission.id IN :permissionIds GROUP BY rp.permission.id")
    List<IdCountProjection> countRolesByPermissionIds(@Param("permissionIds") Set<String> permissionIds);
} 