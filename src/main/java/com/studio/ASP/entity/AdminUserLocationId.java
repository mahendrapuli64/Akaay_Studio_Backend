package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class AdminUserLocationId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "location_id")
    private Long locationId;
}
