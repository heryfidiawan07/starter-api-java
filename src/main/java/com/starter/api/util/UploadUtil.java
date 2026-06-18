package com.starter.api.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Component
public class UploadUtil {

    private static final long MAX_SIZE = 2 * 1024 * 1024; // 2MB
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    @Value("${storage.path:./storage/photos}")
    private String uploadDir;

    @Value("${app.url:http://localhost:8080}")
    private String appUrl;

    public String savePhoto(MultipartFile file) throws IOException {
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("File size exceeds 2MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPEG, PNG, and WebP images are allowed");
        }

        String ext = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };

        String filename = UUID.randomUUID() + ext;
        Path dir = Paths.get(uploadDir);
        Files.createDirectories(dir);
        Files.write(dir.resolve(filename), file.getBytes());
        return filename;
    }

    public void deletePhoto(String filename) {
        if (filename == null || filename.isBlank()) return;
        try {
            Path path = Paths.get(uploadDir, filename);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            System.err.println("Failed to delete photo: " + filename);
        }
    }

    public String buildPhotoUrl(String filename) {
        if (filename == null || filename.isBlank()) return null;
        return appUrl + "/uploads/" + filename;
    }
}
