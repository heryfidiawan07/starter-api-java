package com.starter.api.service;

import com.starter.api.domain.entity.Permission;
import com.starter.api.domain.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public List<Permission> findAll() {
        return permissionRepository.findAll();
    }

    public List<Permission> findTree() {
        List<Permission> all = permissionRepository.findAll();
        Map<String, Permission> map = new LinkedHashMap<>();
        for (Permission p : all) {
            p.setChildren(new ArrayList<>());
            map.put(p.getId(), p);
        }
        List<Permission> roots = new ArrayList<>();
        for (Permission p : all) {
            if (p.getParentId() == null) {
                roots.add(p);
            } else {
                Permission parent = map.get(p.getParentId());
                if (parent != null) {
                    parent.getChildren().add(p);
                }
            }
        }
        return roots;
    }

    public List<Permission> findByRoleId(String roleId) {
        return permissionRepository.findByRoleId(roleId);
    }
}
