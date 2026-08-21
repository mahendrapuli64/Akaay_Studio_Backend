package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "admin_location")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "location_code",
            unique = true,
            nullable = false,
            length = 50
    )
    private String locationCode;

    @Column(
            name = "location_name",
            nullable = false,
            length = 100
    )
    private String locationName;

    @Column(name = "status")
    private Integer status;

    @OneToMany(
            mappedBy = "location",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private Set<AdminUserLocation> userLocations = new HashSet<>();
}
