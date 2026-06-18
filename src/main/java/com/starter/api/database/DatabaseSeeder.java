package com.starter.api.database;

import com.starter.api.domain.entity.Permission;
import com.starter.api.domain.entity.User;
import com.starter.api.domain.repository.PermissionRepository;
import com.starter.api.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements ApplicationRunner {

    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        seedPermissions();
        seedRootUser();
    }

    private void seedPermissions() {
        if (permissionRepository.count() > 0) return;

        // Root categories
        Permission main = save(null, "Main", "main", "category", null);
        Permission settings = save(null, "Settings", "settings", "category", null);

        // Main children
        Permission dashboard = save(main.getId(), "Dashboard", "dashboard", "menu", "/dashboard");

        // Settings children
        Permission admin = save(settings.getId(), "Administrator", "administrator", "category", null);

        // Administrator children
        Permission user = save(admin.getId(), "User", "user", "menu", "/settings/users");
        Permission role = save(admin.getId(), "Role", "role", "menu", "/settings/roles");
        Permission permission = save(admin.getId(), "Permission", "permission", "menu", "/settings/permissions");

        // User actions
        saveActions(user, "user");

        // Role actions
        saveActions(role, "role");

        // Permission actions
        saveAction(permission, "permission", "index");
    }

    private void saveActions(Permission parent, String resource) {
        for (String action : List.of("index", "show", "create", "edit", "delete")) {
            saveAction(parent, resource, action);
        }
    }

    private void saveAction(Permission parent, String resource, String action) {
        String name = resource + ":" + action;
        String label = capitalize(action);
        save(parent.getId(), label, name, "action", null);
    }

    private Permission save(String parentId, String label, String name, String type, String route) {
        Permission p = new Permission();
        p.setParentId(parentId);
        p.setLabel(label);
        p.setName(name);
        p.setType(type);
        p.setRoute(route);
        return permissionRepository.save(p);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private void seedRootUser() {
        if (userRepository.existsByEmail("root@example.com")) return;
        User user = new User();
        user.setName("Root");
        user.setEmail("root@example.com");
        user.setUsername("root");
        user.setPassword(passwordEncoder.encode("password"));
        user.setIsRoot(true);
        user.setIsActive(true);
        user.setEmailVerified(true);
        user.setRole(null);
        userRepository.save(user);
    }
}
