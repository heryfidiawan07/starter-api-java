package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RevokeTokenRequest {
    @NotBlank
    @JsonProperty("refresh_token")
    private String refreshToken;
}
