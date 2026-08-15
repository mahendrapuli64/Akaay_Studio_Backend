package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "asp_mast_home_service_card")
public class HomeServiceCard {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private long id;
	
	@Column(name = "title")
	private String title;
	
	@Column(name = "description")
	private String description;
	
	@Column(name = "image_path")
	private String imagePath;
	
	@Column(name = "status")
	private String status;

	@Transient
	private String base64Image;
}
