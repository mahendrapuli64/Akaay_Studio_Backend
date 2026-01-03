package com.studio.ASP.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.services.UserService;

@RestController
public class AdminController {

	@Autowired
	private UserService userService;
	
	@PostMapping("/admin-login")	
	public ResponseEntity<ResponseModel> adminLogin(@RequestBody RequestModel requestModel)
	{
		return userService.adminLogin(requestModel);
	}
	
	@PostMapping("/admin-Details")	
	public ResponseEntity<ResponseModel> adminDetails()
	{
		return userService.bookDetails();
	}
	
	@PostMapping("/update-booked-details")	
	public ResponseEntity<ResponseModel> updateBookedDetailsStatus(@RequestBody RequestModel requestModel)
	{
		return userService.updateBookedDetailsStatus(requestModel);
	}
}
