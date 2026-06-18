package com.starter.api.domain.repository;

import com.starter.api.domain.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {

    Optional<Permission> findByName(String name);

    // Native query bypasses Hibernate proxy — manually filter soft-deleted rows
    @Query(value = "SELECT p.* FROM permissions p " +
                   "JOIN role_permissions rp ON rp.permission_id = p.id " +
                   "WHERE rp.role_id = :roleId AND p.deleted_at IS NULL", nativeQuery = true)
    List<Permission> findByRoleId(@Param("roleId") String roleId);
}
