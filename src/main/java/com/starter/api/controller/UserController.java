package com.starter.api.controller;

import com.starter.api.domain.entity.User;
import com.starter.api.dto.request.CreateUserRequest;
import com.starter.api.dto.request.UpdateProfileRequest;
import com.starter.api.dto.request.UpdateUserRequest;
import com.starter.api.dto.response.ApiResponse;
import com.starter.api.dto.response.PageMeta;
import com.starter.api.security.UserPrincipal;
import com.starter.api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users")
    @PreAuthorize("@permChecker.check(authentication, 'user:index')")
    public ResponseEntity<?> index(@RequestParam(defaultValue = "") String search,
                                   @RequestParam(defaultValue = "1") int page,
                                   @RequestParam(name = "per_page", defaultValue = "10") int perPage) {
        Page<User> result = userService.findAll(search, page, perPage);
        List<Map<String, Object>> items = result.getContent().stream()
                .map(this::buildUserMap).toList();
        PageMeta meta = new PageMeta(page, perPage, result.getTotalElements(), result.getTotalPages());
        return ApiResponse.okPaged("Users retrieved", items, meta);
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'user:show')")
    public ResponseEntity<?> show(@PathVariable String id) {
        return ApiResponse.ok("User retrieved", buildUserMap(userService.findById(id)));
    }

    @PostMapping("/users")
    @PreAuthorize("@permChecker.check(authentication, 'user:create')")
    public ResponseEntity<?> create(@Valid @RequestBody CreateUserRequest req) {
        return ApiResponse.created("User created", buildUserMap(userService.create(req)));
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'user:edit')")
    public ResponseEntity<?> update(@PathVariable String id, @Valid @RequestBody UpdateUserRequest req) {
        return ApiResponse.ok("User updated", buildUserMap(userService.update(id, req)));
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("@permChecker.check(authentication, 'user:delete')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        userService.delete(id);
        return ApiResponse.ok("User deleted", null);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok("Profile retrieved", buildUserMap(userService.findById(principal.getUserId())));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                            @Valid @RequestBody UpdateProfileRequest req) {
        return ApiResponse.ok("Profile updated", buildUserMap(userService.updateProfile(principal.getUserId(), req)));
    }

    @PostMapping("/profile/photo")
    public ResponseEntity<?> updatePhoto(@AuthenticationPrincipal UserPrincipal principal,
                                          @RequestParam("photo") MultipartFile file) throws IOException {
        return ApiResponse.ok("Photo updated", buildUserMap(userService.updatePhoto(principal.getUserId(), file)));
    }

    private Map<String, Object> buildUserMap(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("name", u.getName());
        m.put("email", u.getEmail());
        m.put("username", u.getUsername());
        m.put("photo", userService.buildPhotoUrl(u.getPhoto()));
        m.put("is_root", u.getIsRoot());
        m.put("is_active", u.getIsActive());
        m.put("email_verified", u.getEmailVerified());
        m.put("role", u.getRole());
        m.put("created_at", u.getCreatedAt());
        m.put("updated_at", u.getUpdatedAt());
        return m;
    }
}
