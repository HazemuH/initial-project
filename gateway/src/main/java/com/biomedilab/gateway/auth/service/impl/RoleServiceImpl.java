package com.biomedilab.gateway.auth.service.impl;

import com.biomedilab.gateway.rbac.dto.RoleMatrixUpdateRequest;
import com.biomedilab.gateway.auth.dto.RoleRequest;
import com.biomedilab.gateway.auth.dto.RoleResponse;
import com.biomedilab.gateway.auth.entity.Permission;
import com.biomedilab.gateway.auth.entity.Role;
import com.biomedilab.gateway.auth.entity.RolePermission;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.repository.PermissionRepository;
import com.biomedilab.gateway.auth.repository.RoleRepository;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.gateway.auth.repository.UserRoleRepository;
import com.biomedilab.gateway.auth.service.RoleService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

	private final RoleRepository roleRepository;
	private final PermissionRepository permissionRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserRepository userRepository;

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public Role create(RoleRequest request) {
		Assert.notNull(request, "RoleRequest must not be null");
		Assert.hasText(request.getRoleName(), "Role name must not be blank");

		if (roleRepository.existsByRoleName(request.getRoleName())) {
			throw new IllegalArgumentException("Role name already exists: " + request.getRoleName());
		}

		Role role = new Role();
		role.setRoleName(request.getRoleName());
		role.setRoleDescription(request.getRoleDescription());
		role.setActive(request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE);
		role.setSystemRole(Boolean.FALSE);

        Role saved = roleRepository.save(role);

        // Apply initial permissions if matrix provided
        if (request.getMatrix() != null && request.getMatrix().getModules() != null && !request.getMatrix().getModules().isEmpty()) {
            java.util.Set<String> desiredPermIds = new java.util.HashSet<>();
            for (RoleMatrixUpdateRequest.ModuleUpdateItem item : request.getMatrix().getModules()) {
                if (item.getPermissionIds() != null && !item.getPermissionIds().isEmpty()) {
                    desiredPermIds.addAll(item.getPermissionIds());
                    continue;
                }
                String moduleCode = item.getModuleCode() != null ? item.getModuleCode().trim() : null;
                java.util.Set<String> actions = item.getActions();
                if (moduleCode == null) {
                    continue;
                }
                if (actions != null && !actions.isEmpty()) {
                    for (String action : actions) {
                        if (action == null || action.isBlank()) continue;
                        String actionUp = action.toUpperCase();
                        String candidate = moduleCode.toUpperCase();
                        boolean endsWithAction = candidate.endsWith("_" + actionUp);
                        if (endsWithAction) {
                            permissionRepository.findByPermissionNameIgnoreCase(moduleCode)
                                .ifPresent(p -> desiredPermIds.add(p.getId()));
                        } else {
                            String permName = moduleCode + "_" + actionUp;
                            permissionRepository.findByPermissionNameIgnoreCase(permName)
                                .ifPresent(p -> desiredPermIds.add(p.getId()));
                        }
                    }
                } else {
                    permissionRepository.findByPermissionNameIgnoreCase(moduleCode)
                        .ifPresent(p -> desiredPermIds.add(p.getId()));
                }
            }

            if (!desiredPermIds.isEmpty()) {
                java.util.List<Permission> perms = permissionRepository.findByIdIn(desiredPermIds);
                for (Permission p : perms) {
                    RolePermission rp = new RolePermission();
                    rp.setRole(saved);
                    rp.setPermission(p);
                    rp.setGrantedAt(java.time.LocalDateTime.now());
                    rp.setGrantedBy("system");
                    rp.setActive(Boolean.TRUE);
                    entityManager.persist(rp);
                }
                entityManager.flush();
                log.info("Assigned {} permissions on create to role {} ({})", perms.size(), saved.getRoleName(), saved.getId());
            }
        }

        log.info("Created role {} ({})", saved.getRoleName(), saved.getId());
        return saved;
	}

	@Override
	public Role update(Role role, RoleRequest request) {
		Assert.notNull(role, "Role must not be null");
		Assert.notNull(role.getId(), "Role ID must not be null");
		Assert.notNull(request, "RoleRequest must not be null");

		role.setRoleName(request.getRoleName());
		role.setRoleDescription(request.getRoleDescription());
		if (request.getIsActive() != null) {
			role.setActive(request.getIsActive());
		}
		Role saved = roleRepository.save(role);

		// Apply matrix updates if provided
		if (request.getMatrix() != null && request.getMatrix().getModules() != null && !request.getMatrix().getModules().isEmpty()) {
			// Resolve desired permission IDs
			java.util.Set<String> desired = new java.util.HashSet<>();
			for (RoleMatrixUpdateRequest.ModuleUpdateItem item : request.getMatrix().getModules()) {
				if (item.getPermissionIds() != null && !item.getPermissionIds().isEmpty()) {
					desired.addAll(item.getPermissionIds());
				} else if (item.getActions() != null && !item.getActions().isEmpty()) {
					for (String action : item.getActions()) {
						String permName = item.getModuleCode() + "_" + action.toUpperCase();
						permissionRepository.findByPermissionNameIgnoreCase(permName).ifPresent(p -> desired.add(p.getId()));
					}
				}
			}

			// Current assigned permissions
			java.util.Set<String> current = saved.getRolePermissions() == null ? java.util.Collections.emptySet() :
				saved.getRolePermissions().stream().map(rp -> rp.getPermission().getId()).collect(java.util.stream.Collectors.toSet());

			java.util.Set<String> toAdd = new java.util.HashSet<>(desired);
			toAdd.removeAll(current);
			java.util.Set<String> toRemove = new java.util.HashSet<>(current);
			toRemove.removeAll(desired);

			if (!toAdd.isEmpty()) {
				List<Permission> perms = permissionRepository.findByIdIn(toAdd);
				for (Permission p : perms) {
					RolePermission rp = new RolePermission();
					rp.setRole(saved);
					rp.setPermission(p);
					rp.setGrantedAt(java.time.LocalDateTime.now());
					rp.setGrantedBy("system");
					rp.setActive(Boolean.TRUE);
					entityManager.persist(rp);
				}
			}
			if (!toRemove.isEmpty()) {
				List<RolePermission> toDelete = entityManager.createQuery(
					"SELECT rp FROM RolePermission rp WHERE rp.role.id = :rid AND rp.permission.id IN :pids",
					RolePermission.class)
					.setParameter("rid", saved.getId())
					.setParameter("pids", toRemove)
					.getResultList();
				for (RolePermission rp : toDelete) {
					entityManager.remove(rp);
				}
			}
		}

		log.info("Updated role {} ({})", saved.getRoleName(), saved.getId());
		return saved;
	}

	@Override
	public void delete(Role role) {
		Assert.notNull(role, "Role must not be null");
		if (Boolean.TRUE.equals(role.isSystemRole())) {
			throw new IllegalStateException("Cannot delete a system role");
		}
		roleRepository.delete(role);
		log.info("Deleted role {} ({})", role.getRoleName(), role.getId());
	}

	@Override
	public Optional<Role> findById(String id) {
		return roleRepository.findById(id);
	}

	@Override
	public Optional<Role> findByRoleName(String roleName) {
		return roleRepository.findByRoleName(roleName);
	}

	@Override
	public Page<Role> findAll(Pageable pageable) {
		return roleRepository.findAll(pageable);
	}

	@Override
	public List<Role> findAllActive() {
		return roleRepository.findByActiveTrue();
	}

	@Override
	public List<Role> findAllSystemRoles() {
		return roleRepository.findBySystemRoleTrue();
	}

	@Override
	public List<Role> findAllNonSystemRoles() {
		return roleRepository.findBySystemRoleFalse();
	}

	@Override
	public void activate(Role role) {
		Assert.notNull(role, "Role must not be null");
		role.setActive(Boolean.TRUE);
		roleRepository.save(role);
		log.info("Activated role {} ({})", role.getRoleName(), role.getId());
	}

	@Override
	public void deactivate(Role role) {
		Assert.notNull(role, "Role must not be null");
		if (Boolean.TRUE.equals(role.isSystemRole())) {
			throw new IllegalStateException("Cannot deactivate a system role");
		}
		role.setActive(Boolean.FALSE);
		roleRepository.save(role);
		log.info("Deactivated role {} ({})", role.getRoleName(), role.getId());
	}

	@Override
	public boolean existsByRoleName(String roleName) {
		return roleRepository.existsByRoleName(roleName);
	}

	@Override
	public void assignPermissions(Role role, Set<String> permissionIds) {
		Assert.notNull(role, "Role must not be null");
		if (permissionIds == null || permissionIds.isEmpty()) {
			return;
		}
		List<Permission> permissions = permissionRepository.findByIdIn(permissionIds);
		Set<String> alreadyAssigned = role.getRolePermissions() != null ?
			role.getRolePermissions().stream().map(rp -> rp.getPermission().getId()).collect(Collectors.toSet()) :
			new HashSet<>();

		for (Permission perm : permissions) {
			if (alreadyAssigned.contains(perm.getId())) {
				continue;
			}
			RolePermission rp = new RolePermission();
			rp.setRole(role);
			rp.setPermission(perm);
			rp.setGrantedAt(LocalDateTime.now());
			rp.setGrantedBy("system");
			rp.setActive(Boolean.TRUE);
			entityManager.persist(rp);
			if (role.getRolePermissions() != null) {
				role.getRolePermissions().add(rp);
			}
		}
		entityManager.flush();
		log.info("Assigned {} permissions to role {} ({})", permissions.size(), role.getRoleName(), role.getId());
	}

	@Override
	public void removePermissions(Role role, Set<String> permissionIds) {
		Assert.notNull(role, "Role must not be null");
		if (permissionIds == null || permissionIds.isEmpty()) {
			return;
		}
		List<RolePermission> toRemove = entityManager.createQuery(
			"SELECT rp FROM RolePermission rp WHERE rp.role.id = :roleId AND rp.permission.id IN :permIds",
			RolePermission.class)
			.setParameter("roleId", role.getId())
			.setParameter("permIds", permissionIds)
			.getResultList();
		for (RolePermission rp : toRemove) {
			entityManager.remove(rp);
		}
		entityManager.flush();
		log.info("Removed {} permissions from role {} ({})", toRemove.size(), role.getRoleName(), role.getId());
	}

	@Override
	public Set<String> getRolePermissions(Role role) {
		List<Permission> perms = permissionRepository.findPermissionsByRole_Id(role.getId());
		return perms.stream().map(Permission::getPermissionName).collect(Collectors.toCollection(HashSet::new));
	}

	@Override
	@org.springframework.transaction.annotation.Transactional(readOnly = true)
	public RoleResponse toResponse(Role role) {
		RoleResponse resp = new RoleResponse();
		resp.setId(role.getId());
		resp.setRoleName(role.getRoleName());
		resp.setRoleDescription(role.getRoleDescription());
		resp.setSystemRole(role.isSystemRole());
		resp.setActive(role.isActive());
		resp.setCreatedAt(role.getCreatedAt());
		resp.setCreatedBy(role.getCreatedBy());
		resp.setUpdatedAt(role.getUpdatedAt());
		resp.setUpdatedBy(role.getUpdatedBy());
		
		// Use database queries instead of accessing lazy-loaded collections
		long userCount = userRoleRepository.countActiveUsersByRoleId(role.getId());
		resp.setUserCount((int) userCount);
		
		long permissionCount = permissionRepository.countPermissionsByRoleId(role.getId());
		resp.setPermissionCount((int) permissionCount);
		
		resp.setPermissions(getRolePermissions(role).stream().sorted().collect(Collectors.toList()));

		// Assigned users for detail drawer
		List<User> users = userRepository.findDistinctByUserRoles_Role_IdAndUserRoles_ActiveTrueAndIsActiveTrue(role.getId());
		List<RoleResponse.AssignedUserItem> assigned = users.stream().map(u -> {
			RoleResponse.AssignedUserItem item = new RoleResponse.AssignedUserItem();
			item.setId(u.getId());
			item.setFullName(u.getFullName());
			item.setUsername(u.getUsername());
			return item;
		}).collect(Collectors.toList());
		resp.setAssignedUsers(assigned);

		// UI-aligned convenience fields
		boolean isSuperAdmin = role.getRoleName() != null && role.getRoleName().equalsIgnoreCase("SUPER_ADMIN");
		if (isSuperAdmin) {
			resp.setAuthority("Full Access");
			int allActivePerms = permissionRepository.findByActiveTrue().size();
			resp.setAuthorityMenuCount(Integer.valueOf(allActivePerms));
		} else {
			resp.setAuthority(permissionCount > 0 ? "Custom" : "None");
			resp.setAuthorityMenuCount((int) permissionCount);
		}
		resp.setTotalUsers((int) userCount);
        resp.setLastEditedAt(role.getUpdatedAt() != null ? role.getUpdatedAt() : role.getCreatedAt());
        resp.setLastEditedBy(role.getUpdatedBy() != null ? role.getUpdatedBy() : role.getCreatedBy());
		return resp;
	}

	@Override
	@org.springframework.transaction.annotation.Transactional(readOnly = true)
	public List<RoleResponse> toResponseList(List<Role> roles) {
		if (roles.isEmpty()) {
			return new ArrayList<>();
		}
		
		// Optimize with batch queries to avoid N+1 issues
		Set<String> roleIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
		
		// Batch fetch user counts
		Map<String, Long> userCounts = userRoleRepository.countActiveUsersByRoleIds(roleIds)
			.stream()
			.collect(Collectors.toMap(projection -> projection.getId(), projection -> projection.getCount()));
		
		// Batch fetch permission counts
		Map<String, Long> permissionCounts = permissionRepository.countPermissionsByRoleIds(roleIds)
			.stream()
			.collect(Collectors.toMap(projection -> projection.getId(), projection -> projection.getCount()));
		
		// Convert to responses using cached counts
		int allActivePerms = permissionRepository.findByActiveTrue().size();
		return roles.stream().map(role -> {
			RoleResponse resp = new RoleResponse();
			resp.setId(role.getId());
			resp.setRoleName(role.getRoleName());
			resp.setRoleDescription(role.getRoleDescription());
			resp.setSystemRole(role.isSystemRole());
			resp.setActive(role.isActive());
			resp.setCreatedAt(role.getCreatedAt());
			resp.setCreatedBy(role.getCreatedBy());
			resp.setUpdatedAt(role.getUpdatedAt());
			resp.setUpdatedBy(role.getUpdatedBy());
			
			// Use cached counts instead of individual queries
			long userCount = userCounts.getOrDefault(role.getId(), 0L);
			resp.setUserCount((int) userCount);
			
			long permissionCount = permissionCounts.getOrDefault(role.getId(), 0L);
			resp.setPermissionCount((int) permissionCount);
			
			resp.setPermissions(getRolePermissions(role).stream().sorted().collect(Collectors.toList()));
			resp.setAssignedUsers(null); // list endpoint does not need heavy payload
			// UI-aligned convenience fields
			boolean isSuperAdmin = role.getRoleName() != null && role.getRoleName().equalsIgnoreCase("SUPER_ADMIN");
			if (isSuperAdmin) {
				resp.setAuthority("Full Access");
				resp.setAuthorityMenuCount(Integer.valueOf(allActivePerms));
			} else {
				resp.setAuthority(permissionCount > 0 ? "Custom" : "None");
				resp.setAuthorityMenuCount((int) permissionCount);
			}
			resp.setTotalUsers((int) userCount);
            resp.setLastEditedAt(role.getUpdatedAt() != null ? role.getUpdatedAt() : role.getCreatedAt());
            resp.setLastEditedBy(role.getUpdatedBy() != null ? role.getUpdatedBy() : role.getCreatedBy());
			return resp;
		}).collect(Collectors.toList());
	}
} 