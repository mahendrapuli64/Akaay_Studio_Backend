package com.studio.ASP.entity;

import java.awt.print.Book;
import java.util.List;

import jakarta.persistence.*;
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
	
//	@Column(name = "images")
//    @Basic(fetch = FetchType.LAZY)
//	private byte[] image;
	
	@Column(name="type")
	private String type;
	
	@Column(name = "type_color")
	private String typeColor;
	
	@Column(name="total_people")
	private String totalPeople;
	
	@Column(name="extra_person_charge")
	private String  extraPersonCharge;

    @Column(name = "image_path")
    private String imagePath;
	
	@Transient
	private List<String> slots;
	
	@Transient
	private List<String> bookedSlots;
	
	@Transient
	private List<String> expiredSlots;
	
}
