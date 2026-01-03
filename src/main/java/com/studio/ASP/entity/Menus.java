package com.studio.ASP.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="asp_mast_menus")
public class Menus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private long id;
	
	@Column(name="menu_name")
	private String menuName;
	
	@Column(name="menu_url")
	private String menuUrl;
	
	@Column(name="status")
	private String status;
	
	@Column(name="priority")
	private String priority;
}
