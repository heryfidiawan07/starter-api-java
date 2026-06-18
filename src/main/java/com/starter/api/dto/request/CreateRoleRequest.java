package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateRoleRequest {
    @NotBlank @Size(min = 2, max = 100)
    private String name;
    private String description;
    @JsonProperty("permission_ids")
    private List<String> permissionIds;
}
