package com.starter.api.service;

import com.starter.api.domain.entity.Permission;
import com.starter.api.domain.entity.Role;
import com.starter.api.domain.repository.PermissionRepository;
import com.starter.api.domain.repository.RoleRepository;
import com.starter.api.domain.repository.UserRepository;
import com.starter.api.dto.request.CreateRoleRequest;
import com.starter.api.dto.request.UpdateRoleRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    public Page<Role> findAll(String search, int page, int perPage) {
        if (perPage > 100) perPage = 100;
        PageRequest pageable = PageRequest.of(page - 1, perPage);
        String q = (search != null && !search.isBlank()) ? search : null;
        return roleRepository.findAllWithSearch(q, pageable);
    }

    public List<Role> findAllList() {
        return roleRepository.findAll();
    }

    public Role findById(String id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Role not found"));
    }

    @Transactional
    public Role create(CreateRoleRequest req) {
        if (roleRepository.existsByName(req.getName())) {
            throw new IllegalArgumentException("Role name already taken");
        }
        Role role = new Role();
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        if (req.getPermissionIds() != null && !req.getPermissionIds().isEmpty()) {
            List<Permission> perms = permissionRepository.findAllById(req.getPermissionIds());
            role.setRawPermissions(perms);
        }
        return roleRepository.save(role);
    }

    @Transactional
    public Role update(String id, UpdateRoleRequest req) {
        Role role = findById(id);
        if (req.getName() != null && !req.getName().isBlank()) {
            if (!req.getName().equals(role.getName()) && roleRepository.existsByName(req.getName())) {
                throw new IllegalArgumentException("Role name already taken");
            }
            role.setName(req.getName());
        }
        if (req.getDescription() != null) {
            role.setDescription(req.getDescription());
        }
        if (req.getPermissionIds() != null) {
            List<Permission> perms = permissionRepository.findAllById(req.getPermissionIds());
            role.setRawPermissions(perms);
        }
        return roleRepository.save(role);
    }

    @Transactional
    public void delete(String id) {
        Role role = findById(id);
        if (userRepository.existsByRoleId(id)) {
            throw new IllegalStateException("Cannot delete role that is assigned to users");
        }
        roleRepository.delete(role);
    }
}
