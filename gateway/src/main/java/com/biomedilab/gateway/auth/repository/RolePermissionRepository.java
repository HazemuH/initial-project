package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, String>, JpaSpecificationExecutor<RolePermission> {
    @Query("SELECT rp.permission.id FROM RolePermission rp WHERE rp.role.id = :roleId AND rp.active = true")
    List<String> findActivePermissionIdsByRole(@Param("roleId") String roleId);

    @Modifying
    @Query("UPDATE RolePermission rp SET rp.active = false WHERE rp.role.id = :roleId AND rp.permission.id IN :permissionIds")
    int deactivatePermissions(@Param("roleId") String roleId, @Param("permissionIds") Set<String> permissionIds);

    @Modifying
    @Query("UPDATE RolePermission rp SET rp.active = true WHERE rp.role.id = :roleId AND rp.permission.id IN :permissionIds")
    int activatePermissions(@Param("roleId") String roleId, @Param("permissionIds") Set<String> permissionIds);
}

