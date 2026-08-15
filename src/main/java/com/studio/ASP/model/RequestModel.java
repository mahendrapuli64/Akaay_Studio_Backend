package com.studio.ASP.model;

import java.util.List;

import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.studio.ASP.entity.Decoration;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RequestModel {

	@NotNull(message = "name is required ")
    @Pattern(regexp = "^[A-Za-z .'-]+$", message = "Invalid name")
	public String name;
	
	@NotNull(message = "id is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number")
	public String mobileNumber;
	
	public String id;
	
	public String bookingDate;
	
	@JsonAlias("name")
	public String bookingName;
	
	public String theaterName;
	
	public String slot;
	
	public String basePeople;
	
	public String extraPeople;
	
	public String totalPeople;
	
	public String extraCharges;
	
	public String totalAmount;
	
	public String occasionName;
	
	public String nickName;
	
	public List<Decoration> decorations;
	
	public MultipartFile file;
	
	public String advanceAmount;
	
	public String balancedAmount;
	
	public String bookingId;
	
	public String status;
	
	public String decorationCharges;
	
	public String email;
	
	public String password;
	
	public String razorpayOrderId;
	
	public String razorpayPaymentId;
	
	public String razorpaySignature;
	
	public String emailId;
	
	public String address;
	
	public String dateOfBirth;

    public String location;

    public String theaterId;

    public String demo;

    public String hashCode;

    public String mode;
}
