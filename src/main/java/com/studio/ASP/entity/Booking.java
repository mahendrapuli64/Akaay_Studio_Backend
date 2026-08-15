package com.studio.ASP.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="asp_mast_booking")
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)      
	private Long id;
	
	@Column(name="name")
	private String name;
	
	@Column(name="mobile_number")
	private String mobileNumber;
	
	@Column(name="booked_date")
	private String bookedDate;
	
	@Column(name="booked_time_id")
	private String bookedTimeId;

    @Column(name = "location")
    private String location;
	
	@Column(name="created_by")
	private String createdBy;
	
	@Column(name="created_date")
	private LocalDateTime createdDate;
	
	@Column(name="modified_by")
	private String modifiedBy;
	
	@Column(name="modified_date")
	private String modifiedDate;
	
	@Column(name="theater_id")
	private String theaterId;
	
	@Column(name="booking_id")
	private String bookingId;
	
	@Column(name="booking_status")
	private String bookingStatus;
	
	@Column(name="base_people")
	private String basePeople;
	
	@Column(name="extra_people")
	private String extraPeople;
	
	@Column(name="total_amount")
	private String totalAmount;
	
	@Column(name="occasion")
	private String occasion;
	
	@Column(name="nickname")
	private String nickName;
	
	@Column(name = "dob")
	private String dateOfBirth;
	
	@Column(name = "email")
	private String emailId;

	
	@Column(name = "address")
	private String address;
	
	@Column(name = "mode")
	private String mode;
	
}
