package com.starter.api.service;

import com.starter.api.domain.entity.Role;
import com.starter.api.domain.entity.User;
import com.starter.api.domain.repository.RoleRepository;
import com.starter.api.domain.repository.UserRepository;
import com.starter.api.dto.request.CreateUserRequest;
import com.starter.api.dto.request.UpdateUserRequest;
import com.starter.api.dto.request.UpdateProfileRequest;
import com.starter.api.util.UploadUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UploadUtil uploadUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Page<User> findAll(String search, int page, int perPage) {
        if (perPage > 100) perPage = 100;
        PageRequest pageable = PageRequest.of(page - 1, perPage);
        String q = (search != null && !search.isBlank()) ? search : null;
        return userRepository.findAllWithSearch(q, pageable);
    }

    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public User create(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already taken");
        }
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setIsRoot(false);
        user.setIsActive(true);
        user.setEmailVerified(false);
        if (req.getRoleId() != null) {
            Role role = roleRepository.findById(req.getRoleId())
                    .orElseThrow(() -> new NoSuchElementException("Role not found"));
            user.setRole(role);
        }
        return userRepository.save(user);
    }

    public User update(String id, UpdateUserRequest req) {
        User user = findById(id);
        if (req.getName() != null) user.setName(req.getName());
        if (req.getIsActive() != null) user.setIsActive(req.getIsActive());
        if (req.getRoleId() != null) {
            if (req.getRoleId().isBlank()) {
                user.setRole(null);
            } else {
                Role role = roleRepository.findById(req.getRoleId())
                        .orElseThrow(() -> new NoSuchElementException("Role not found"));
                user.setRole(role);
            }
        }
        return userRepository.save(user);
    }

    public void delete(String id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    public User updateProfile(String userId, UpdateProfileRequest req) {
        User user = findById(userId);
        if (req.getName() != null && !req.getName().isBlank()) user.setName(req.getName());
        if (req.getUsername() != null && !req.getUsername().isBlank()) {
            if (!req.getUsername().equals(user.getUsername()) && userRepository.existsByUsername(req.getUsername())) {
                throw new IllegalArgumentException("Username already taken");
            }
            user.setUsername(req.getUsername());
        }
        return userRepository.save(user);
    }

    public User updatePhoto(String userId, MultipartFile file) throws IOException {
        User user = findById(userId);
        String oldPhoto = user.getPhoto();
        String filename = uploadUtil.savePhoto(file);
        user.setPhoto(filename);
        User saved = userRepository.save(user);
        if (oldPhoto != null && !oldPhoto.isBlank()) {
            uploadUtil.deletePhoto(oldPhoto);
        }
        return saved;
    }

    public String buildPhotoUrl(String filename) {
        return uploadUtil.buildPhotoUrl(filename);
    }
}
