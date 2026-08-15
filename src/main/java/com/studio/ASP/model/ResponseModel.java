package com.studio.ASP.model;

import java.awt.print.Book;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.studio.ASP.entity.Booking;
import com.studio.ASP.entity.Decoration;
import com.studio.ASP.entity.Expenses;
import com.studio.ASP.entity.HomeCard;
import com.studio.ASP.entity.HomeServiceCard;
import com.studio.ASP.entity.Menus;
import com.studio.ASP.entity.Occasions;
import com.studio.ASP.entity.Theater;
import com.studio.ASP.entity.Time;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseModel {

	public int statusCode;
	public String statusMessage;
	public String id;
	public String name;
	public String mobileNumber;
	public List<Theater> theaters;
	public List<Time> times;
	public List<Booking> bookedTime;
	public List<Menus> menus;
	public List<HomeCard> homeCard;
	public List<HomeServiceCard> homeServiceCard;
	public List<Occasions> occasions;
	public List<Map<String, Object>> decoration;
	public BookingDetails bookedDetails;
	public List<Expenses> bookedExpenses;
	public List<Map<String, Object>> adminBookingPendingDetails;
	public String data;
	public String orderId;
	public String publicKey;
    public String keyCode;
    public String bookingId;
}
