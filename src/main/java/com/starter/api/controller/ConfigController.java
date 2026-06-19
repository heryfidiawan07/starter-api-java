package com.starter.api.controller;

import com.starter.api.dto.response.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/config")
public class ConfigController {

    @Value("${google.client-id:}")
    private String googleClientId;

    @Value("${facebook.client-id:}")
    private String facebookClientId;

    @GetMapping
    public ResponseEntity<?> getConfig() {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("google_client_id", googleClientId);
        data.put("facebook_app_id", facebookClientId);
        return ApiResponse.ok("Config retrieved", data);
    }
}
