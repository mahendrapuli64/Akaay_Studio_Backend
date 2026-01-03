package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "app_properties")
@Data
public class AppProperty {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prop_key", unique = true)
    private String propKey;

    @Column(name = "prop_value")
    private String propValue;
}

