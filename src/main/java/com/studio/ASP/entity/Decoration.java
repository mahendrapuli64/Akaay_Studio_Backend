package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asp_mast_decoration")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Decoration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100)
    private String name;

    @Column(length = 100)
    private String location;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] image;

    @Column(length = 100)
    private String price;

    @Column(length = 100)
    private String parent;
    
    @Column(length = 45)
    private String status;

    @Column(length = 45)
    private String priority;

    @Column(name = "created_date", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdDate;

    @Column(name = "created_by", length = 45)
    private String createdBy;

    @Column(name = "modified_date", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime modifiedDate;

    @Column(name = "modified_by", length = 45)
    private String modifiedBy;
}
