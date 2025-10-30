package com.biomedilab.gateway.auth.service;

import com.biomedilab.gateway.auth.dto.RoleRequest;
import com.biomedilab.gateway.auth.dto.RoleResponse;
import com.biomedilab.gateway.auth.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service interface for role management
 * Provides CRUD operations and business logic for roles
 */
public interface RoleService {
    
    /**
     * Create a new role
     * 
     * @param request role creation request
     * @return created role
     */
    Role create(RoleRequest request);
    
    /**
     * Update an existing role
     * 
     * @param role existing role
     * @param request update request
     * @return updated role
     */
    Role update(Role role, RoleRequest request);
    
    /**
     * Delete a role
     * 
     * @param role role to delete
     */
    void delete(Role role);
    
    /**
     * Find role by ID
     * 
     * @param id role ID
     * @return optional role
     */
    Optional<Role> findById(String id);
    
    /**
     * Find role by name
     * 
     * @param roleName role name
     * @return optional role
     */
    Optional<Role> findByRoleName(String roleName);
    
    /**
     * Find all roles with pagination
     * 
     * @param pageable pagination parameters
     * @return page of roles
     */
    Page<Role> findAll(Pageable pageable);
    
    /**
     * Find all active roles
     * 
     * @return list of active roles
     */
    List<Role> findAllActive();
    
    /**
     * Find all system roles
     * 
     * @return list of system roles
     */
    List<Role> findAllSystemRoles();
    
    /**
     * Find all non-system roles
     * 
     * @return list of non-system roles
     */
    List<Role> findAllNonSystemRoles();
    
    /**
     * Activate a role
     * 
     * @param role role to activate
     */
    void activate(Role role);
    
    /**
     * Deactivate a role
     * 
     * @param role role to deactivate
     */
    void deactivate(Role role);
    
    /**
     * Check if a role name already exists
     * 
     * @param roleName role name to check
     * @return true if role name exists
     */
    boolean existsByRoleName(String roleName);
    
    /**
     * Assign permissions to a role
     * 
     * @param role role to assign permissions to
     * @param permissionIds set of permission IDs to assign
     */
    void assignPermissions(Role role, Set<String> permissionIds);
    
    /**
     * Remove permissions from a role
     * 
     * @param role role to remove permissions from
     * @param permissionIds set of permission IDs to remove
     */
    void removePermissions(Role role, Set<String> permissionIds);
    
    /**
     * Get all permissions for a role
     * 
     * @param role role entity
     * @return set of permissions
     */
    Set<String> getRolePermissions(Role role);
    
    /**
     * Get role response DTO
     * 
     * @param role role entity
     * @return role response DTO
     */
    RoleResponse toResponse(Role role);
    
    /**
     * Get role response DTOs for a list of roles
     * 
     * @param roles list of role entities
     * @return list of role response DTOs
     */
    List<RoleResponse> toResponseList(List<Role> roles);
} 