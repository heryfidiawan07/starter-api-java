package com.starter.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RoleLookupResponse {
    private String id;
    private String name;
}
