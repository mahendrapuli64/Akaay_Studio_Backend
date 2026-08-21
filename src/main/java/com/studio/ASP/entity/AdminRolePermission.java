package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin_role_permission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminRolePermission {

    @EmbeddedId
    private AdminRolePermissionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId")
    @JoinColumn(
            name = "role_id",
            nullable = false
    )
    private AdminRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("permissionId")
    @JoinColumn(
            name = "permission_id",
            nullable = false
    )
    private AdminPermission permission;
}
