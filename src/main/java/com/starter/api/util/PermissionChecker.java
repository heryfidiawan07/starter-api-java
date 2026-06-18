package com.starter.api.util;

import com.starter.api.domain.entity.Permission;
import com.starter.api.domain.entity.User;
import com.starter.api.domain.repository.PermissionRepository;
import com.starter.api.domain.repository.UserRepository;
import com.starter.api.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component("permChecker")
@RequiredArgsConstructor
public class PermissionChecker {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public boolean check(Authentication authentication, String permissionName) {
        if (authentication == null || !authentication.isAuthenticated()) return false;
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserPrincipal up)) return false;
        if (up.isRoot()) return true;

        User user = userRepository.findByIdWithRole(up.getUserId()).orElse(null);
        if (user == null || user.getRole() == null) return false;

        List<Permission> perms = permissionRepository.findByRoleId(user.getRole().getId());
        return perms.stream().anyMatch(p -> permissionName.equals(p.getName()));
    }
}
