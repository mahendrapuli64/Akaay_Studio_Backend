package com.studio.ASP.model;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.studio.ASP.entity.Decoration;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RequestModel {

	@NotNull(message = "name is required ")
	public String name;
	
	@NotNull(message = "id is required")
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
	
	
	
}
