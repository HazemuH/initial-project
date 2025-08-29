package com.bmi.bot.gateway.auth.service.impl;

import com.bmi.bot.gateway.auth.entity.Permission;
import com.bmi.bot.gateway.auth.entity.Role;
import com.bmi.bot.gateway.auth.entity.RolePermission;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.UserRole;
import com.bmi.bot.gateway.auth.repository.PermissionRepository;
import com.bmi.bot.gateway.auth.repository.RoleRepository;
import com.bmi.bot.gateway.auth.repository.UserRoleRepository;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RbacServiceImplTest {

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RbacServiceImpl rbacService;

    private User testUser;
    private Role testRole;
    private Permission testPermission;
    private UserRole testUserRole;
    private RolePermission testRolePermission;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-1");
        testUser.setUsername("testuser");
        testUser.setIsActive(true);
        testUser.setLastActivity(LocalDateTime.now());

        testRole = new Role();
        testRole.setId("role-1");
        testRole.setRoleName("ADMIN");
        testRole.setActive(true);
        testRole.setSystemRole(false);

        testPermission = new Permission();
        testPermission.setId("perm-1");
        testPermission.setPermissionName("READ_USERS");
        testPermission.setResourceType(Permission.ResourceType.API);
        testPermission.setResourcePath("/api/users");
        testPermission.setHttpMethod(Permission.HttpMethod.GET);
        testPermission.setAction(Permission.Action.VIEW);
        testPermission.setActive(true);

        testUserRole = new UserRole();
        testUserRole.setId("ur-1");
        testUserRole.setUser(testUser);
        testUserRole.setRole(testRole);
        testUserRole.setActive(true);

        testRolePermission = new RolePermission();
        testRolePermission.setId("rp-1");
        testRolePermission.setRole(testRole);
        testRolePermission.setPermission(testPermission);
        testRolePermission.setActive(true);
        testRolePermission.setGrantedAt(LocalDateTime.now());
        testRolePermission.setGrantedBy("admin");

        // Set up the role permissions collection
        Set<RolePermission> rolePermissions = new HashSet<>();
        rolePermissions.add(testRolePermission);
        testRole.setRolePermissions(rolePermissions);
    }

    @Test
    void shouldCheckUserPermission() {
        // Given
        Set<Permission> permissions = new HashSet<>();
        permissions.add(testPermission);
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasPermission = rbacService.hasPermission(testUser, "READ_USERS");
        
        // Then
        assertThat(hasPermission).isTrue();
        verify(userRoleRepository).findByUserAndActiveTrue(testUser);
    }

    @Test
    void shouldReturnFalseForNonExistentPermission() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasPermission = rbacService.hasPermission(testUser, "NON_EXISTENT");
        
        // Then
        assertThat(hasPermission).isFalse();
    }

    @Test
    void shouldReturnFalseForInactivePermission() {
        // Given
        testPermission.setActive(false);
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasPermission = rbacService.hasPermission(testUser, "READ_USERS");
        
        // Then
        assertThat(hasPermission).isFalse();
    }

    @Test
    void shouldCheckApiPermission() {
        // Given
        Set<Permission> permissions = new HashSet<>();
        permissions.add(testPermission);
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasApiPermission = rbacService.hasApiPermission(testUser, "/api/users", "GET", "VIEW");
        
        // Then
        assertThat(hasApiPermission).isTrue();
    }

    @Test
    void shouldReturnFalseForApiPermissionWithWrongMethod() {
        // Given
        Set<Permission> permissions = new HashSet<>();
        permissions.add(testPermission);
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasApiPermission = rbacService.hasApiPermission(testUser, "/api/users", "POST", "VIEW");
        
        // Then
        assertThat(hasApiPermission).isFalse();
    }

    @Test
    void shouldCheckMenuPermission() {
        // Given
        Permission menuPermission = new Permission();
        menuPermission.setResourceType(Permission.ResourceType.MENU);
        menuPermission.setResourcePath("/admin/users");
        menuPermission.setAction(Permission.Action.VIEW);
        menuPermission.setActive(true);
        
        // Create a RolePermission for the menu permission
        RolePermission menuRolePermission = new RolePermission();
        menuRolePermission.setId("rp-menu-1");
        menuRolePermission.setRole(testRole);
        menuRolePermission.setPermission(menuPermission);
        menuRolePermission.setActive(true);
        menuRolePermission.setGrantedAt(LocalDateTime.now());
        menuRolePermission.setGrantedBy("admin");
        
        // Add the menu permission to the role's permissions
        testRole.getRolePermissions().add(menuRolePermission);
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasMenuPermission = rbacService.hasMenuPermission(testUser, "/admin/users");
        
        // Then
        assertThat(hasMenuPermission).isTrue();
    }

    @Test
    void shouldCheckUserRole() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasRole = rbacService.hasRole(testUser, "ADMIN");
        
        // Then
        assertThat(hasRole).isTrue();
    }

    @Test
    void shouldReturnFalseForNonExistentRole() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasRole = rbacService.hasRole(testUser, "USER");
        
        // Then
        assertThat(hasRole).isFalse();
    }

    @Test
    void shouldCheckUserAnyRole() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasAnyRole = rbacService.hasAnyRole(testUser, "ADMIN", "USER");
        
        // Then
        assertThat(hasAnyRole).isTrue();
    }

    @Test
    void shouldReturnFalseForUserAnyRole() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasAnyRole = rbacService.hasAnyRole(testUser, "USER", "MODERATOR");
        
        // Then
        assertThat(hasAnyRole).isFalse();
    }

    @Test
    void shouldCheckUserAllRoles() {
        // Given
        Role secondRole = new Role();
        secondRole.setRoleName("USER");
        secondRole.setActive(true);
        
        UserRole secondUserRole = new UserRole();
        secondUserRole.setRole(secondRole);
        secondUserRole.setActive(true);
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole, secondUserRole));
        
        // When
        boolean hasAllRoles = rbacService.hasAllRoles(testUser, "ADMIN", "USER");
        
        // Then
        assertThat(hasAllRoles).isTrue();
    }

    @Test
    void shouldReturnFalseForUserAllRoles() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean hasAllRoles = rbacService.hasAllRoles(testUser, "ADMIN", "USER");
        
        // Then
        assertThat(hasAllRoles).isFalse();
    }

    @Test
    void shouldGetUserRoles() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        Set<Role> userRoles = rbacService.getUserRoles(testUser);
        
        // Then
        assertThat(userRoles).hasSize(1);
        assertThat(userRoles.iterator().next().getRoleName()).isEqualTo("ADMIN");
    }

    @Test
    void shouldGetUserPermissions() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        Set<Permission> userPermissions = rbacService.getUserPermissions(testUser);
        
        // Then
        assertThat(userPermissions).isNotNull();
    }

    @Test
    void shouldGetUserApiPermissions() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        Set<Permission> apiPermissions = rbacService.getUserApiPermissions(testUser);
        
        // Then
        assertThat(apiPermissions).isNotNull();
    }

    @Test
    void shouldGetUserMenuPermissions() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        Set<Permission> menuPermissions = rbacService.getUserMenuPermissions(testUser);
        
        // Then
        assertThat(menuPermissions).isNotNull();
    }

    @Test
    void shouldGetUserFunctionPermissions() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        Set<Permission> functionPermissions = rbacService.getUserFunctionPermissions(testUser);
        
        // Then
        assertThat(functionPermissions).isNotNull();
    }

    @Test
    void shouldCheckCanPerformAction() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean canPerform = rbacService.canPerformAction(testUser, "API", "/api/users", "GET", "VIEW");
        
        // Then
        assertThat(canPerform).isTrue();
    }

    @Test
    void shouldReturnFalseForCanPerformAction() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        boolean canPerform = rbacService.canPerformAction(testUser, "API", "/api/users", "POST", "CREATE");
        
        // Then
        assertThat(canPerform).isFalse();
    }

    @Test
    void shouldGetUsersWithRole() {
        // Given
        when(userRepository.findDistinctByUserRoles_Role_RoleNameAndUserRoles_ActiveTrueAndIsActiveTrue("ADMIN"))
            .thenReturn(Arrays.asList(testUser));
        
        // When
        List<User> usersWithRole = rbacService.getUsersWithRole("ADMIN");
        
        // Then
        assertThat(usersWithRole).hasSize(1);
        assertThat(usersWithRole.get(0).getUsername()).isEqualTo("testuser");
    }

    @Test
    void shouldGetUsersWithPermission() {
        // Given
        when(userRoleRepository.findAll())
            .thenReturn(Arrays.asList(testUserRole));
        
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        List<User> usersWithPermission = rbacService.getUsersWithPermission("READ_USERS");
        
        // Then
        assertThat(usersWithPermission).isNotNull();
    }

    @Test
    void shouldCheckNeedsPermissionRefresh() {
        // Given
        testUser.setLastActivity(LocalDateTime.now().minusMinutes(20));
        
        // When
        boolean needsRefresh = rbacService.needsPermissionRefresh(testUser);
        
        // Then
        assertThat(needsRefresh).isTrue();
    }

    @Test
    void shouldNotNeedPermissionRefresh() {
        // Given
        testUser.setLastActivity(LocalDateTime.now().minusMinutes(5));
        
        // When
        boolean needsRefresh = rbacService.needsPermissionRefresh(testUser);
        
        // Then
        assertThat(needsRefresh).isFalse();
    }

    @Test
    void shouldRefreshUserPermissions() {
        // When
        rbacService.refreshUserPermissions(testUser);
        
        // Then
        // Method should complete without exception
        assertThat(true).isTrue();
    }

    @Test
    void shouldGetUserPermissionSummary() {
        // Given
        when(userRoleRepository.findByUserAndActiveTrue(testUser))
            .thenReturn(Arrays.asList(testUserRole));
        
        // When
        String summary = rbacService.getUserPermissionSummary(testUser);
        
        // Then
        assertThat(summary).contains("testuser");
        assertThat(summary).contains("ADMIN");
    }

    @Test
    void shouldThrowExceptionForNullUser() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasPermission(null, "READ_USERS"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("User cannot be null");
    }

    @Test
    void shouldThrowExceptionForEmptyPermissionName() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasPermission(testUser, ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Permission name cannot be empty");
    }

    @Test
    void shouldThrowExceptionForNullPath() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasApiPermission(testUser, null, "GET", "VIEW"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Path cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyMethod() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasApiPermission(testUser, "/api/users", "", "VIEW"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("HTTP method cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyAction() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasApiPermission(testUser, "/api/users", "GET", ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Action cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyMenuPath() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasMenuPermission(testUser, ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Menu path cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyRoleName() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasRole(testUser, ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Role name cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyRoleNames() {
        // When & Then
        assertThatThrownBy(() -> rbacService.hasAnyRole(testUser))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Role names cannot be empty");
    }

    @Test
    void shouldThrowExceptionForEmptyPermissionNameInGetUsers() {
        // When & Then
        assertThatThrownBy(() -> rbacService.getUsersWithPermission(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Permission name cannot be empty");
    }

    @Test
    void shouldHandleNullLastActivity() {
        // Given
        testUser.setLastActivity(null);
        
        // When
        boolean needsRefresh = rbacService.needsPermissionRefresh(testUser);
        
        // Then
        assertThat(needsRefresh).isTrue();
    }
} 