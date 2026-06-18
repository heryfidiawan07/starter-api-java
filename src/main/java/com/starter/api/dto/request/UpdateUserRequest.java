package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Size(min = 2, max = 100)
    private String name;
    @JsonProperty("role_id")
    private String roleId;
    @JsonProperty("is_active")
    private Boolean isActive;
}
