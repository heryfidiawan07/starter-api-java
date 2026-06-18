package com.starter.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SocialAuthRequest {
    @NotBlank
    @JsonProperty("access_token")
    private String accessToken;
}
