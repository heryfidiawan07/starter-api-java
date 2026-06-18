package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank
    @JsonProperty("current_password")
    private String currentPassword;
    @NotBlank @Size(min = 8)
    @JsonProperty("new_password")
    private String newPassword;
}
