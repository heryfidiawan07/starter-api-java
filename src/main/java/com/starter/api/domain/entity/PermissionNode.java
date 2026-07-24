package com.starter.api.domain.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PermissionNode {
    private String id;
    private String label;
    private String name;
    private String type;
    private String icon;
    private String route;
    private List<PermissionNode> children = new ArrayList<>();
    private List<PermissionAction> actions = new ArrayList<>();
}
