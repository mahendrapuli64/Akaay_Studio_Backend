package com.studio.ASP.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

@Table(name="asp_mast_images")
@Data
@Entity
public class Images {

		@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id;

	    @Column(name = "name", length = 100)
	    private String name;

	    @Column(name = "image", nullable = false)
	    private byte[] image;

	    @Column(name = "image_name", length = 100)
	    private String imageName;

	    @Column(name = "status", length = 45)
	    private String status;

	    @Column(name = "priority", length = 45)
	    private String priority;

}
