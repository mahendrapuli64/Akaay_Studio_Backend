package com.studio.ASP.entity;

import java.awt.print.Book;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name="asp_mast_theater")
public class Theater {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private int id;
	
	@Column(name="name")
	private String name;
	
	@Column(name = "location")
	private String location;
	
	@Column(name="max_people")
	private String maxPeople;
	
	@Column(name="price")
	private String price;
	
	@Column(name="status")
	private String status;
	
	@Column(name="priority")
	private String priority;
	
	@Column(name = "images")
	private byte[] image;
	
	@Column(name="type")
	private String type;
	
	@Column(name = "type_color")
	private String typeColor;
	
	@Column(name="total_people")
	private String totalPeople;
	
	@Column(name="extra_person_charge")
	private String  extraPersonCharge;;
	
	@Transient
	private List<String> slots;
	
	@Transient
	private List<String> bookedSlots;
	
	@Transient
	private List<String> expiredSlots;
	
}
