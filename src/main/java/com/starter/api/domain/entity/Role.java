package com.starter.api.domain.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "roles")
@SQLDelete(sql = "UPDATE roles SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter @Setter @NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Role {

    @Id
    @Column(name = "id", length = 36, updatable = false, nullable = false)
    private String id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @JsonIgnore
    private List<Permission> rawPermissions = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    void onCreate() {
        if (this.id == null) this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Transient
    private List<java.util.Map<String, Object>> menus;

    @Transient
    private List<PermissionNode> permissions = new ArrayList<>();
    
    @PostLoad
    public void buildPermissionTree() {
        this.permissions = new ArrayList<>();
        if (this.rawPermissions == null || this.rawPermissions.isEmpty()) {
            return;
        }

        Map<String, PermissionNode> nodeMap = new HashMap<>();

        for (Permission p : this.rawPermissions) {
            if ("category".equals(p.getType()) || "menu".equals(p.getType())) {
                PermissionNode node = new PermissionNode(
                    p.getId(),
                    p.getLabel(),
                    p.getName(),
                    p.getType(),
                    p.getIcon(),
                    p.getRoute(),
                    new ArrayList<>(),
                    new ArrayList<>()
                );
                nodeMap.put(p.getId(), node);
            }
        }

        for (Permission p : this.rawPermissions) {
            if ("category".equals(p.getType())) {
                PermissionNode node = nodeMap.get(p.getId());
                if (node != null) {
                    this.permissions.add(node);
                }
            } else if ("menu".equals(p.getType())) {
                if (p.getParentId() != null) {
                    PermissionNode parent = nodeMap.get(p.getParentId());
                    PermissionNode node = nodeMap.get(p.getId());
                    if (parent != null && node != null) {
                        parent.getChildren().add(node);
                    }
                }
            } else if ("action".equals(p.getType())) {
                if (p.getParentId() != null) {
                    PermissionNode parent = nodeMap.get(p.getParentId());
                    if (parent != null) {
                        parent.getActions().add(new PermissionAction(
                            p.getId(),
                            p.getName(),
                            p.getLabel()
                        ));
                    }
                }
            }
        }
    }
}
