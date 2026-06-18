package com.starter.api.controller;

import com.starter.api.dto.response.ApiResponse;
import com.starter.api.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @PreAuthorize("@permChecker.check(authentication, 'permission:index')")
    public ResponseEntity<?> index() {
        return ApiResponse.ok("Permissions retrieved", permissionService.findAll());
    }

    @GetMapping("/tree")
    @PreAuthorize("@permChecker.check(authentication, 'permission:index')")
    public ResponseEntity<?> tree() {
        return ApiResponse.ok("Permission tree retrieved", permissionService.findTree());
    }

    @GetMapping("/by-role/{roleId}")
    @PreAuthorize("@permChecker.check(authentication, 'permission:index')")
    public ResponseEntity<?> byRole(@PathVariable String roleId) {
        return ApiResponse.ok("Role permissions retrieved", permissionService.findByRoleId(roleId));
    }
}
