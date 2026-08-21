package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin_user_location")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserLocation {

    @EmbeddedId
    private AdminUserLocationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private AdminUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("locationId")
    @JoinColumn(
            name = "location_id",
            nullable = false
    )
    private AdminLocation location;
}
