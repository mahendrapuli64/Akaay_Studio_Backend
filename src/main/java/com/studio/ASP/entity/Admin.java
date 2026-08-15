package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asp_mast_admin")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email_id", nullable = false, length = 100)
    private String emailId;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "location")
    private String location;

    @Column(name = "role")
    private String role;

    @Column(name="hashcode")
    public String hashCode;

}
