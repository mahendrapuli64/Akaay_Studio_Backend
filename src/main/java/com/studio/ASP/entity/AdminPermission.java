package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "admin_permission")
public class AdminPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "permission_name",
            nullable = false,
            unique = true
    )
    private String permissionName;

    @ManyToMany(mappedBy = "permissions")
    private Set<AdminRole> roles =
            new HashSet<>();
}