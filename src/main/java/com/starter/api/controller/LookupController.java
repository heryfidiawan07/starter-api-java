package com.starter.api.controller;

import com.starter.api.dto.response.ApiResponse;
import com.starter.api.dto.response.RoleLookupResponse;
import com.starter.api.service.PermissionService;
import com.starter.api.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/lookup")
@RequiredArgsConstructor
public class LookupController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    @GetMapping("/roles")
    public ResponseEntity<?> roles() {
        List<RoleLookupResponse> data = roleService.findAllList().stream()
                .map(r -> new RoleLookupResponse(r.getId(), r.getName()))
                .collect(Collectors.toList());
        return ApiResponse.ok("Roles retrieved", data);
    }

    @GetMapping("/permissions")
    public ResponseEntity<?> permissions() {
        return ApiResponse.ok("Permissions retrieved", permissionService.findAll());
    }
}
