package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.Role;
import com.biomedilab.gateway.rbac.dto.RoleDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for role-related database operations
 */
@Repository
public interface RoleRepository extends 
    JpaRepository<Role, String>, 
    JpaSpecificationExecutor<Role> {
    
    /**
     * Find role by role name
     * 
     * @param roleName role name to search for
     * @return optional role
     */
    Optional<Role> findByRoleName(String roleName);
    
    /**
     * Find role by role name (case-insensitive)
     * 
     * @param roleName role name to search for
     * @return optional role
     */
    Optional<Role> findByRoleNameIgnoreCase(String roleName);
    
    /**
     * Find all active roles
     * 
     * @return list of active roles
     */
    List<Role> findByActiveTrue();
    
    /**
     * Find all system roles
     * 
     * @return list of system roles
     */
    List<Role> findBySystemRoleTrue();
    
    /**
     * Find all non-system roles
     * 
     * @return list of non-system roles
     */
    List<Role> findBySystemRoleFalse();
    
    /**
     * Find roles by active status
     * 
     * @param active active status
     * @return list of roles
     */
    List<Role> findByActive(Boolean active);
    
    /**
     * Check if role exists by role name
     * 
     * @param roleName role name to check
     * @return true if role exists
     */
    boolean existsByRoleName(String roleName);
    
    /**
     * Check if role exists by role name (case-insensitive)
     * 
     * @param roleName role name to check
     * @return true if role exists
     */
    boolean existsByRoleNameIgnoreCase(String roleName);
    
    /**
     * Find roles by partial role name match
     * 
     * @param roleName partial role name
     * @return list of matching roles
     */
    List<Role> findByRoleNameContainingIgnoreCase(String roleName);
    
    /**
     * Find roles by description containing text
     * 
     * @param description partial description text
     * @return list of matching roles
     */
    List<Role> findByRoleDescriptionContainingIgnoreCase(String description);
    
    /**
     * Find roles by active status
     * 
     * @param active active status
     * @return count of roles
     */
    long countByActive(Boolean active);
    
    /**
     * Count system roles
     * 
     * @return count of system roles
     */
    long countBySystemRoleTrue();
    
    /**
     * Find roles that are not assigned to any users
     * Use correct field name 'active' from UserRole entity.
     * 
     * @return list of unassigned roles
     */
    @Query("SELECT r FROM Role r WHERE r.id NOT IN (SELECT DISTINCT ur.role.id FROM UserRole ur WHERE ur.active = true)")
    List<Role> findUnassignedRoles();
    
    /**
     * Find roles assigned to a specific user
     * Use correct field names 'active' in both Role and UserRole entities.
     * 
     * @param userId user ID
     * @return list of roles assigned to the user
     */
    @Query("SELECT r FROM Role r JOIN UserRole ur ON r.id = ur.role.id WHERE ur.user.id = :userId AND ur.active = true AND r.active = true")
    List<Role> findRolesByUser_Id(@Param("userId") String userId);
    
    /**
     * Find roles with permission count (legacy tuple)
     */
    @Query("SELECT r, COUNT(rp.permission.id) as permissionCount FROM Role r LEFT JOIN r.rolePermissions rp WHERE r.active = true GROUP BY r ORDER BY r.roleName")
    List<Object[]> findRolesWithPermissionCount();

    /**
     * Find role summaries as DTO (preferred)
     */
    @Query("SELECT new com.biomedilab.gateway.rbac.dto.RoleDto(r.id, r.roleName, r.roleDescription, r.active, r.systemRole, COUNT(rp.permission.id)) "
        + "FROM Role r LEFT JOIN r.rolePermissions rp "
        + "WHERE r.active = true "
        + "GROUP BY r.id, r.roleName, r.roleDescription, r.active, r.systemRole "
        + "ORDER BY r.roleName")
    List<RoleDto> findRoleSummaries();

    /**
     * Find role summaries as pageable DTOs (preferred)
     */
    @Query(value = "SELECT new com.biomedilab.gateway.rbac.dto.RoleDto(r.id, r.roleName, r.roleDescription, r.active, r.systemRole, COUNT(rp.permission.id)) "
        + "FROM Role r LEFT JOIN r.rolePermissions rp "
        + "WHERE r.active = true "
        + "GROUP BY r.id, r.roleName, r.roleDescription, r.active, r.systemRole",
        countQuery = "SELECT COUNT(r) FROM Role r WHERE r.active = true")
    Page<RoleDto> findRoleSummaries(Pageable pageable);

    /**
     * Find role entities by specification with paging
     */
    org.springframework.data.domain.Page<Role> findAll(org.springframework.data.jpa.domain.Specification<Role> specification, Pageable pageable);

    /**
     * Find a single role summary by id as DTO
     */
    @Query("SELECT new com.biomedilab.gateway.rbac.dto.RoleDto(r.id, r.roleName, r.roleDescription, r.active, r.systemRole, COUNT(rp.permission.id)) "
        + "FROM Role r LEFT JOIN r.rolePermissions rp "
        + "WHERE r.id = :roleId "
        + "GROUP BY r.id, r.roleName, r.roleDescription, r.active, r.systemRole")
    Optional<RoleDto> findRoleSummaryById(@Param("roleId") String roleId);
} 