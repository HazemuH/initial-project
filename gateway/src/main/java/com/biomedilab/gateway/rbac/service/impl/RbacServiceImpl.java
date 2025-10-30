package com.biomedilab.gateway.rbac.service.impl;

import com.biomedilab.gateway.auth.entity.Permission;
import com.biomedilab.gateway.auth.entity.Role;
import com.biomedilab.gateway.auth.entity.RolePermission;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.entity.UserRole;
import com.biomedilab.gateway.auth.repository.PermissionRepository;
import com.biomedilab.gateway.auth.repository.RolePermissionRepository;
import com.biomedilab.gateway.auth.repository.RoleRepository;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.gateway.auth.repository.UserRoleRepository;
import com.biomedilab.gateway.auth.repository.projection.IdCountProjection;
import com.biomedilab.gateway.common.exception.BusinessException;
import com.biomedilab.gateway.rbac.dto.ModuleActionItemDto;
import com.biomedilab.gateway.rbac.dto.ModuleDto;
import com.biomedilab.gateway.rbac.dto.ModuleGroupDto;
import com.biomedilab.gateway.rbac.dto.PermissionSummaryDto;
import com.biomedilab.gateway.rbac.dto.RoleCreateRequest;
import com.biomedilab.gateway.rbac.dto.RoleDto;
import com.biomedilab.gateway.rbac.dto.RoleMatrixResponse;
import com.biomedilab.gateway.rbac.dto.RoleMatrixUpdateRequest;
import com.biomedilab.gateway.rbac.dto.RolePermissionSummaryDto;
import com.biomedilab.gateway.rbac.dto.RoleUpdateRequest;
import com.biomedilab.gateway.rbac.dto.RoleUserSummaryDto;
import com.biomedilab.gateway.rbac.dto.UserRoleSummaryDto;
import com.biomedilab.gateway.rbac.exception.RbacErrorCode;
import com.biomedilab.gateway.rbac.service.RbacService;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.util.BeanCopyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RbacServiceImpl implements RbacService {

	private static final String ERR_ROLE_NOT_FOUND = RbacErrorCode.ROLE_NOT_FOUND.name();
	private static final String ERR_USER_NOT_FOUND = RbacErrorCode.USER_NOT_FOUND.name();
	private static final String ERR_USER_ROLE_NOT_FOUND = RbacErrorCode.USER_ROLE_NOT_FOUND.name();
	private static final String ERR_ROLE_DELETE_FORBIDDEN = RbacErrorCode.ROLE_DELETE_FORBIDDEN.name();
	private static final String ERR_ROLE_NAME_CONFLICT = RbacErrorCode.ROLE_NAME_CONFLICT.name();

	private final RoleRepository roleRepository;
	private final PermissionRepository permissionRepository;
	private final UserRepository userRepository;
	private final UserRoleRepository userRoleRepository;
	private final RolePermissionRepository rolePermissionRepository;
	private final EntitySpecificationBuilder<RolePermission> rolePermissionSpecificationBuilder;
	private final EntitySpecificationBuilder<Role> roleSpecificationBuilder;
	private final EntitySpecificationBuilder<Permission> permissionSpecificationBuilder;
	private final EntitySpecificationBuilder<UserRole> userRoleSpecificationBuilder;

	@Override
	@Transactional(readOnly = true)
	public List<RoleDto> getRoles() {
		return roleRepository.findRoleSummaries();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RoleDto> getRoles(Criteria criteria, Pageable pageable) {
		Page<Role> roles = roleRepository.findAll(criteria.toSpecification(roleSpecificationBuilder), pageable);
		Set<String> roleIds = roles.map(Role::getId).toSet();
		Map<String, Long> counts = permissionRepository.countPermissionsByRoleIds(roleIds)
			.stream()
			.collect(Collectors.toMap(IdCountProjection::getId, IdCountProjection::getCount));
		return roles.map(r -> new RoleDto(
			r.getId(),
			r.getRoleName(),
			r.getRoleDescription(),
			r.getActive(),
			r.getSystemRole(),
			counts.getOrDefault(r.getId(), 0L)
		));
	}

	@Override
	@Transactional
	public RoleDto createRole(RoleCreateRequest request) {
		if (request.getRoleName() == null || request.getRoleName().isBlank()) {
			throw new BusinessException("roleName is required", ERR_ROLE_NAME_CONFLICT, HttpStatus.BAD_REQUEST);
		}
		if (roleRepository.existsByRoleNameIgnoreCase(request.getRoleName())) {
			throw new BusinessException("Role name already exists: " + request.getRoleName(), ERR_ROLE_NAME_CONFLICT, HttpStatus.CONFLICT);
		}
		Role role = new Role();
		role.setRoleName(request.getRoleName());
		role.setRoleDescription(request.getRoleDescription());
		role.setActive(request.getActive() != null ? request.getActive() : true);
		role.setSystemRole(Boolean.FALSE);
		Role saved = roleRepository.save(role);
		RoleDto dto = new RoleDto();
		BeanCopyUtil.copyPropertiesExcludeNull(saved, dto);
		dto.setPermissionCount(0L);
		return dto;
	}

	@Override
	@Transactional(readOnly = true)
	public RoleDto getRoleById(String roleId) {
		return roleRepository.findRoleSummaryById(roleId)
			.orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
	}

	@Override
	@Transactional
	public RoleDto updateRole(String roleId, RoleUpdateRequest request) {
		Role role = roleRepository.findById(roleId).orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
		if (request.getRoleDescription() != null) role.setRoleDescription(request.getRoleDescription());
		if (request.getActive() != null && role.canBeDeactivated()) role.setActive(request.getActive());
		roleRepository.save(role);
		return roleRepository.findRoleSummaryById(roleId)
			.orElseThrow(() -> new BusinessException("Role not found after update: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
	}

	@Override
	@Transactional
	public void deleteRole(String roleId) {
		Role role = roleRepository.findById(roleId).orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
		if (!role.canBeDeleted()) {
			throw new BusinessException("System role cannot be deleted", ERR_ROLE_DELETE_FORBIDDEN, HttpStatus.FORBIDDEN);
		}
		roleRepository.delete(role);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PermissionSummaryDto> getPermissions() {
		return permissionRepository.findPermissionSummaries();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<PermissionSummaryDto> getPermissions(Criteria criteria, Pageable pageable) {
		// Handle null or empty criteria gracefully
		Page<Permission> perms;
		if (criteria == null || criteria.isEmpty()) {
			perms = permissionRepository.findAll(pageable);
		} else {
			perms = permissionRepository.findAll(criteria.toSpecification(permissionSpecificationBuilder), pageable);
		}
		Set<String> permIds = perms.map(Permission::getId).toSet();
		Map<String, Long> counts = permissionRepository.countRolesByPermissionIds(permIds)
			.stream()
			.collect(Collectors.toMap(IdCountProjection::getId, IdCountProjection::getCount));
		return perms.map(p -> new PermissionSummaryDto(
			p.getId(),
			p.getPermissionName(),
			p.getPermissionDescription(),
			p.getResourceType(),
			p.getHttpMethod(),
			p.getResourcePath(),
			p.getAction(),
			p.isActive(),
			counts.getOrDefault(p.getId(), 0L)
		));
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RolePermissionSummaryDto> getRolePermissions(Criteria criteria, Pageable pageable) {
		// Handle null or empty criteria gracefully
		Page<RolePermission> data;
		if (criteria == null || criteria.isEmpty()) {
			data = rolePermissionRepository.findAll(pageable);
		} else {
			data = rolePermissionRepository.findAll(criteria.toSpecification(rolePermissionSpecificationBuilder), pageable);
		}
		return data.map(rp -> RolePermissionSummaryDto.builder()
			.id(rp.getId())
			.roleId(rp.getRoleId())
			.roleName(rp.getRoleName())
			.permissionId(rp.getPermissionId())
			.permissionName(rp.getPermissionName())
			.active(rp.isActive())
			.build());
	}

	@Override
	@Transactional(readOnly = true)
	public Page<UserRoleSummaryDto> getUserRoles(Criteria criteria, Pageable pageable) {
		// Handle null or empty criteria gracefully
		Page<UserRole> data;
		if (criteria == null || criteria.isEmpty()) {
			data = userRoleRepository.findAll(pageable);
		} else {
			data = userRoleRepository.findAll(criteria.toSpecification(userRoleSpecificationBuilder), pageable);
		}
		return data.map(ur -> UserRoleSummaryDto.builder()
			.id(ur.getId())
			.roleName(ur.getRoleName())
			.active(ur.isActive())
			.build());
	}

	// ===== Permission checking methods (merged) =====

	@Override
	@Cacheable(value = "userPermissions", key = "#user.id")
	public boolean hasPermission(User user, String permissionName) {
		Assert.notNull(user, "User cannot be null");
		Assert.hasText(permissionName, "Permission name cannot be empty");
		Set<Permission> userPermissions = getUserPermissions(user);
		return userPermissions.stream().anyMatch(p -> permissionName.equals(p.getPermissionName()) && p.isActive());
	}

	@Override
	@Cacheable(value = "userApiPermissions", key = "#user.id + '_' + #path + '_' + #method + '_' + #action")
	public boolean hasApiPermission(User user, String path, String method, String action) {
		Assert.notNull(user, "User cannot be null");
		Assert.hasText(path, "Path cannot be empty");
		Assert.hasText(method, "HTTP method cannot be empty");
		Assert.hasText(action, "Action cannot be empty");
		Set<Permission> apiPermissions = getUserApiPermissions(user);
		return apiPermissions.stream().anyMatch(p -> p.matchesApiRequest(path, method) && action.equals(p.getAction().name()) && p.isActive());
	}

	@Override
	@Cacheable(value = "userMenuPermissions", key = "#user.id + '_' + #menuPath")
	public boolean hasMenuPermission(User user, String menuPath) {
		Assert.notNull(user, "User cannot be null");
		Assert.hasText(menuPath, "Menu path cannot be empty");
		Set<Permission> menuPermissions = getUserMenuPermissions(user);
		return menuPermissions.stream().anyMatch(p -> menuPath.equals(p.getResourcePath()) && Permission.Action.VIEW.equals(p.getAction()) && p.isActive());
	}

	@Override
	@Cacheable(value = "userRoles", key = "#user.id")
	public boolean hasRole(User user, String roleName) {
		Assert.notNull(user, "User cannot be null");
		Assert.hasText(roleName, "Role name cannot be empty");
		Set<Role> roles = getUserRoles(user);
		return roles.stream().anyMatch(r -> roleName.equals(r.getRoleName()) && r.isActive());
	}

	@Override
	@Cacheable(value = "userAnyRoles", key = "#user.id + '_' + #roleNames.hashCode()")
	public boolean hasAnyRole(User user, String... roleNames) {
		Assert.notNull(user, "User cannot be null");
		Assert.notEmpty(roleNames, "Role names cannot be empty");
		Set<Role> roles = getUserRoles(user);
		return roles.stream().anyMatch(r -> r.isActive() && java.util.Arrays.stream(roleNames).anyMatch(name -> name.equals(r.getRoleName())));
	}

	@Override
	@Cacheable(value = "userAllRoles", key = "#user.id + '_' + #roleNames.hashCode()")
	public boolean hasAllRoles(User user, String... roleNames) {
		Assert.notNull(user, "User cannot be null");
		Assert.notEmpty(roleNames, "Role names cannot be empty");
		Set<Role> roles = getUserRoles(user);
		Set<String> userRoleNames = roles.stream().filter(Role::isActive).map(Role::getRoleName).collect(java.util.stream.Collectors.toSet());
		return java.util.Arrays.stream(roleNames).allMatch(userRoleNames::contains);
	}

	@Override
	@Transactional(readOnly = true)
	public Set<Role> getUserRoles(User user) {
		List<UserRole> userRoles = userRoleRepository.findByUserAndActiveTrue(user);
		return userRoles.stream().filter(UserRole::isValid).map(UserRole::getRole).filter(Role::isActive).collect(java.util.stream.Collectors.toSet());
	}

	@Override
	@Cacheable(value = "userPermissions", key = "#user.id")
	public Set<Permission> getUserPermissions(User user) {
		Set<Role> roles = getUserRoles(user);
		java.util.Set<Permission> permissions = new java.util.HashSet<>();
		for (Role role : roles) {
			permissions.addAll(role.getRolePermissions().stream().map(rp -> rp.getPermission()).filter(Permission::isActive).collect(java.util.stream.Collectors.toSet()));
		}
		return permissions;
	}

	@Override
	@Cacheable(value = "userApiPermissions", key = "#user.id")
	public Set<Permission> getUserApiPermissions(User user) {
		Set<Permission> all = getUserPermissions(user);
		return all.stream().filter(Permission::isApiPermission).collect(java.util.stream.Collectors.toSet());
	}

	@Override
	@Cacheable(value = "userMenuPermissions", key = "#user.id")
	public Set<Permission> getUserMenuPermissions(User user) {
		Set<Permission> all = getUserPermissions(user);
		return all.stream().filter(Permission::isMenuPermission).collect(java.util.stream.Collectors.toSet());
	}

	@Override
	@Cacheable(value = "userFunctionPermissions", key = "#user.id")
	public Set<Permission> getUserFunctionPermissions(User user) {
		Set<Permission> all = getUserPermissions(user);
		return all.stream().filter(Permission::isFunctionPermission).collect(java.util.stream.Collectors.toSet());
	}

    @Override
    @Transactional(readOnly = true)
    public RoleMatrixResponse getRoleMatrix(String roleId) {
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        List<ModuleGroupDto> master = buildModuleActionMaster();
        Set<String> current = new HashSet<>(rolePermissionRepository.findActivePermissionIdsByRole(roleId));

        // mark checked
        for (ModuleGroupDto g : master) {
            for (ModuleDto m : g.getModules()) {
                for (ModuleActionItemDto a : m.getActions()) {
                    a.setChecked(current.contains(a.getPermissionId()));
                }
            }
        }

        return RoleMatrixResponse.builder()
            .roleId(role.getId())
            .roleName(role.getRoleName())
            .roleDescription(role.getRoleDescription())
            .groups(master)
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "matrixMaster")
    public java.util.List<ModuleGroupDto> getMatrixMaster() {
        return buildModuleActionMaster();
    }

    @Override
    @Transactional
    @CacheEvict(value = {"userPermissions", "userApiPermissions", "userMenuPermissions", "userFunctionPermissions"}, allEntries = true)
    public int updateRoleMatrix(String roleId, RoleMatrixUpdateRequest request) {
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        // Resolve incoming permission IDs
        Set<String> desiredPermIds = new HashSet<>();
        if (request != null && request.getModules() != null) {
            for (RoleMatrixUpdateRequest.ModuleUpdateItem item : request.getModules()) {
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
                        // If moduleCode already ends with _ACTION, treat moduleCode as the full permission name
                        String permNameCandidate = moduleCode.toUpperCase();
                        boolean endsWithAction = permNameCandidate.endsWith("_" + actionUp);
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
                    // No actions provided: attempt to treat moduleCode as full permission name
                    permissionRepository.findByPermissionNameIgnoreCase(moduleCode)
                        .ifPresent(p -> desiredPermIds.add(p.getId()));
                }
            }
        }

        // Current active permissions
        Set<String> current = new HashSet<>(rolePermissionRepository.findActivePermissionIdsByRole(roleId));

        // To activate and to deactivate
        Set<String> toActivate = new HashSet<>(desiredPermIds);
        toActivate.removeAll(current);
        Set<String> toDeactivate = new HashSet<>(current);
        toDeactivate.removeAll(desiredPermIds);

        int changed = 0;
        if (!toDeactivate.isEmpty()) {
            changed += rolePermissionRepository.deactivatePermissions(role.getId(), toDeactivate);
        }

        if (!toActivate.isEmpty()) {
            // Create missing RolePermission rows or reactivate existing
            List<Permission> perms = permissionRepository.findByIdIn(toActivate);
            Map<String, Permission> map = perms.stream().collect(Collectors.toMap(Permission::getId, p -> p));
            for (String pid : toActivate) {
                Permission p = map.get(pid);
                if (p == null) continue;
                RolePermission rp = new RolePermission();
                rp.setRole(role);
                rp.setPermission(p);
                rp.setActive(true);
                rp.setGrantedAt(java.time.LocalDateTime.now());
                rolePermissionRepository.save(rp);
                changed++;
            }
        }

        return changed;
    }

    /**
     * Build module-action master structure from MENU-type permissions.
     * Kept internal since we removed the public master endpoint.
     */
    private List<ModuleGroupDto> buildModuleActionMaster() {
        List<Permission> menuPerms = permissionRepository.findByResourceType(Permission.ResourceType.MENU);
        Map<String, ModuleGroupDto> groupMap = new HashMap<>();
        Map<String, ModuleDto> moduleMap = new HashMap<>();

        Map<String, Map<String, String>> moduleActionPerm = new HashMap<>();
        for (Permission p : menuPerms) {
            String permName = p.getPermissionName();
            String[] parts = permName.split("_");
            if (parts.length < 2) {
                continue;
            }
            String groupCode = parts[0];
            String moduleCode = parts.length >= 3 ? parts[0] + "_" + parts[1] : parts[0];

            groupMap.computeIfAbsent(groupCode, k -> ModuleGroupDto.builder()
                .code(groupCode)
                .name(groupCode)
                .modules(new ArrayList<>())
                .build());

            moduleMap.computeIfAbsent(moduleCode, k -> {
                ModuleDto m = ModuleDto.builder()
                    .code(moduleCode)
                    .name(moduleCode)
                    .actions(new ArrayList<>())
                    .build();
                groupMap.get(groupCode).getModules().add(m);
                return m;
            });

            moduleActionPerm
                .computeIfAbsent(moduleCode, k -> new HashMap<>())
                .put(p.getAction().name(), p.getId());
        }

        for (ModuleDto module : moduleMap.values()) {
            Map<String, String> actionPerm = moduleActionPerm.getOrDefault(module.getCode(), java.util.Collections.emptyMap());
            // Only include actions that actually have a permissionId
            for (java.util.Map.Entry<String, String> e : actionPerm.entrySet()) {
                String actionCode = e.getKey();
                String permId = e.getValue();
                if (permId == null) continue;
                module.getActions().add(ModuleActionItemDto.builder()
                    .code(actionCode)
                    .name(actionCode.substring(0, 1) + actionCode.substring(1).toLowerCase())
                    .permissionId(permId)
                    .build());
            }
        }

        return new ArrayList<>(groupMap.values());
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<RoleUserSummaryDto> getUsersInRole(String roleId, org.springframework.data.domain.Pageable pageable) {
        roleRepository.findById(roleId)
            .orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
        return userRepository.findRoleUsers(roleId, pageable);
    }

	@Override
	@Cacheable(value = "userActionPermissions", key = "#user.id + '_' + #resourceType + '_' + #resourcePath + '_' + #httpMethod + '_' + #action")
	public boolean canPerformAction(User user, String resourceType, String resourcePath, String httpMethod, String action) {
		Assert.notNull(user, "User cannot be null");
		Assert.hasText(resourceType, "Resource type cannot be empty");
		Assert.hasText(action, "Action cannot be empty");
		Set<Permission> perms = getUserPermissions(user);
		return perms.stream().anyMatch(p -> resourceType.equals(p.getResourceType().name()) && (resourcePath == null || resourcePath.equals(p.getResourcePath())) && (httpMethod == null || httpMethod.equals(p.getHttpMethod().name())) && action.equals(p.getAction().name()) && p.isActive());
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> getUsersWithRole(String roleName) {
		return userRepository.findDistinctByUserRoles_Role_RoleNameAndUserRoles_ActiveTrueAndIsActiveTrue(roleName);
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> getUsersWithPermission(String permissionName) {
		Assert.hasText(permissionName, "Permission name cannot be empty");
		List<User> allUsers = userRoleRepository.findAll().stream().filter(UserRole::isValid).map(UserRole::getUser).filter(User::getIsActive).distinct().collect(java.util.stream.Collectors.toList());
		return allUsers.stream().filter(u -> hasPermission(u, permissionName)).collect(java.util.stream.Collectors.toList());
	}

	@Override
	public boolean needsPermissionRefresh(User user) {
		Assert.notNull(user, "User cannot be null");
		java.time.LocalDateTime lastActivity = user.getLastActivity();
		if (lastActivity == null) return true;
		java.time.LocalDateTime cacheExpiry = lastActivity.plusMinutes(15);
		return java.time.LocalDateTime.now().isAfter(cacheExpiry);
	}

	@Override
	@CacheEvict(value = {"userPermissions", "userApiPermissions", "userMenuPermissions", "userFunctionPermissions", "userRoles", "userAnyRoles", "userAllRoles", "userActionPermissions"}, key = "#user.id")
	public void refreshUserPermissions(User user) {
		Assert.notNull(user, "User cannot be null");
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserRoleSummaryDto> getUserRoles(String userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found: " + userId, ERR_USER_NOT_FOUND, HttpStatus.NOT_FOUND));
		return userRoleRepository.findUserRoleSummariesByUserId(user.getId());
	}

	@Override
	@Transactional
	public void assignRole(String userId, String roleId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found: " + userId, ERR_USER_NOT_FOUND, HttpStatus.NOT_FOUND));
		Role role = roleRepository.findById(roleId).orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
		Optional<UserRole> active = userRoleRepository.findByUserAndRoleAndActiveTrue(user, role);
		if (active.isPresent()) {
			return;
		}
		List<UserRole> existing = userRoleRepository.findByUserAndRole(user, role);
		for (UserRole ur : existing) {
			if (!ur.isActive()) {
				ur.setActive(true);
				userRoleRepository.save(ur);
				return;
			}
		}
		UserRole ur = new UserRole();
		ur.setUser(user);
		ur.setRole(role);
		ur.setActive(true);
		userRoleRepository.save(ur);
	}

	@Override
	@Transactional
	public void removeRole(String userId, String roleId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found: " + userId, ERR_USER_NOT_FOUND, HttpStatus.NOT_FOUND));
		Role role = roleRepository.findById(roleId).orElseThrow(() -> new BusinessException("Role not found: " + roleId, ERR_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
		UserRole ur = userRoleRepository.findByUserAndRoleAndActiveTrue(user, role)
			.orElseThrow(() -> new BusinessException("User role not found", ERR_USER_ROLE_NOT_FOUND, HttpStatus.NOT_FOUND));
		ur.setActive(false);
		userRoleRepository.save(ur);
	}
}

