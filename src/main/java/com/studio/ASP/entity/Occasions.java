package com.studio.ASP.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "asp_mast_occasion")
public class Occasions {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "id")
	    private Long id;

	    @Column(name = "title")
	    private String title;

	    @Column(name = "image_path")
	    private String imagePath;

	    @Column(name = "status")
	    private String status;

	    @Column(name = "priority")
	    private String priority;

}
