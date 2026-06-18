package com.starter.api.controller;

import com.starter.api.domain.entity.Role;
import com.starter.api.dto.request.CreateRoleRequest;
import com.starter.api.dto.request.UpdateRoleRequest;
import com.starter.api.dto.response.ApiResponse;
import com.starter.api.dto.response.PageMeta;
import com.starter.api.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("@permChecker.check(authentication, 'role:index')")
    public ResponseEntity<?> index(@RequestParam(defaultValue = "") String search,
                                   @RequestParam(defaultValue = "1") int page,
                                   @RequestParam(name = "per_page", defaultValue = "10") int perPage) {
        Page<Role> result = roleService.findAll(search, page, perPage);
        PageMeta meta = new PageMeta(page, perPage, result.getTotalElements(), result.getTotalPages());
        return ApiResponse.okPaged("Roles retrieved", result.getContent(), meta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'role:show')")
    public ResponseEntity<?> show(@PathVariable String id) {
        return ApiResponse.ok("Role retrieved", roleService.findById(id));
    }

    @PostMapping
    @PreAuthorize("@permChecker.check(authentication, 'role:create')")
    public ResponseEntity<?> create(@Valid @RequestBody CreateRoleRequest req) {
        return ApiResponse.created("Role created", roleService.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'role:edit')")
    public ResponseEntity<?> update(@PathVariable String id, @Valid @RequestBody UpdateRoleRequest req) {
        return ApiResponse.ok("Role updated", roleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'role:delete')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        roleService.delete(id);
        return ApiResponse.ok("Role deleted", null);
    }
}
