package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name="asp_mast_homeimages")
public class HomeCard {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private long id;
	
	@Column(name = "status")
	private String status;

    @Column(name = "image_path")
    private String imagePath;
	
	 @Transient
	private String base64Image;
}
