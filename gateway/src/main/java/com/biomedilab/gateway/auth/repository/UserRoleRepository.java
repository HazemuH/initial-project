package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.Role;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.entity.UserRole;
import com.biomedilab.gateway.auth.repository.projection.IdCountProjection;
import com.biomedilab.gateway.rbac.dto.UserRoleSummaryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository for UserRole entity operations
 */
@Repository
public interface UserRoleRepository extends 
    JpaRepository<UserRole, String>, 
    JpaSpecificationExecutor<UserRole> {
    
    /**
     * Find user roles by user
     * @param user the user entity
     * @return list of user roles
     */
    List<UserRole> findByUser(User user);
    
    /**
     * Find active user roles by user
     * @param user the user entity
     * @return list of active user roles
     */
    List<UserRole> findByUserAndActiveTrue(User user);
    
    /**
     * Projection: user role summaries by user ID (active only)
     * @param userId user id
     * @return list of user role summaries
     */
    @Query("SELECT new com.biomedilab.gateway.rbac.dto.UserRoleSummaryDto(r.id, r.roleName, ur.active) "
        + "FROM UserRole ur JOIN ur.role r "
        + "WHERE ur.user.id = :userId AND ur.active = true "
        + "ORDER BY r.roleName")
    List<UserRoleSummaryDto> findUserRoleSummariesByUserId(@Param("userId") String userId);
    
    /**
     * Find user roles by user and role
     * @param user the user entity
     * @param role the role entity
     * @return list of user roles
     */
    List<UserRole> findByUserAndRole(User user, Role role);
    
    /**
     * Find active user role by user and role
     * @param user the user entity
     * @param role the role entity
     * @return optional user role
     */
    Optional<UserRole> findByUserAndRoleAndActiveTrue(User user, Role role);
    
    /**
     * Count user roles by user
     * @param user the user entity
     * @return count of user roles
     */
    long countByUser(User user);
    
    /**
     * Count active user roles by user
     * @param user the user entity
     * @return count of active user roles
     */
    long countByUserAndActiveTrue(User user);
    
    /**
     * Find users by role ID
     * @param roleId the role ID
     * @return list of users with the role
     */
    
    /**
     * Deprecated: fetching users by role is handled by UserRepository derived methods.
     */
    
    /**
     * Deactivate user roles by user
     * @param userId the user ID
     * @return number of updated records
     */
    @Modifying
    @Query("UPDATE UserRole ur SET ur.active = false WHERE ur.user.id = :userId")
    int deactivateByUserId(@Param("userId") String userId);
    
    /**
     * Deactivate user roles by role
     * @param roleId the role ID
     * @return number of updated records
     */
    @Modifying
    @Query("UPDATE UserRole ur SET ur.active = false WHERE ur.role.id = :roleId")
    int deactivateByRoleId(@Param("roleId") String roleId);
    
    /**
     * Count active users by role ID
     * @param roleId the role ID
     * @return count of active users assigned to the role
     */
    @Query("SELECT COUNT(ur.user.id) FROM UserRole ur WHERE ur.role.id = :roleId AND ur.active = true")
    long countActiveUsersByRoleId(@Param("roleId") String roleId);
    
    /**
     * Batch count active users by role IDs
     * @param roleIds set of role IDs
     * @return list of role ID and user count projections
     */
    @Query("SELECT ur.role.id as id, COUNT(ur.user.id) as count FROM UserRole ur WHERE ur.role.id IN :roleIds AND ur.active = true GROUP BY ur.role.id")
    List<IdCountProjection> countActiveUsersByRoleIds(@Param("roleIds") Set<String> roleIds);
} 