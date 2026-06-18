package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank @Size(min = 2, max = 100)
    private String name;
    @NotBlank @Email
    private String email;
    @NotBlank @Size(min = 3, max = 50)
    private String username;
    @NotBlank @Size(min = 8)
    private String password;
    @JsonProperty("role_id")
    private String roleId;
}
