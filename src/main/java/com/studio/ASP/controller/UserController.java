package com.studio.ASP.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.services.UserService;

@RestController
public class UserController {
	
	@Autowired
	public UserService userService;

	
	@PostMapping("/menuitems")
	public ResponseEntity<ResponseModel> getMenus()
	{
		return userService.getAllMenus();
	}
	
	@PostMapping("/homeimages")
	public ResponseEntity<ResponseModel> getHomeImages()
	{
		return userService.getHomeImages();
	}
	
	@PostMapping("/homeservicecard")
	public ResponseEntity<ResponseModel> getHomeServiceCard()
	{
		return userService.getHomeServiceCard();
	}
	
	@PostMapping("/saveuserdetails")
	public ResponseEntity<ResponseModel> saveUserDetails(@RequestBody RequestModel requestModel)
	{
		return userService.saveUserDetails(requestModel);	
	}
	
	@PostMapping("/getpackages")	
	public ResponseEntity<ResponseModel> getALLTheatersDetails(@RequestBody RequestModel requestModel)
	{
		return userService.getALLTheatersDetails(requestModel);	
	}
	
	@PostMapping("/get-occasion")	
	public ResponseEntity<ResponseModel> getOccasions()
	{
		return userService.getOccasions();	
	}
	
	@PostMapping("/save-occasion")	
	public ResponseEntity<ResponseModel> saveOccasions(@RequestBody RequestModel requestModel)
	{
		return userService.saveOccasions(requestModel);	
	}
	
	@PostMapping("/get-decoration")	
	public ResponseEntity<ResponseModel> getDecoration(@RequestBody RequestModel requestModel)
	{
		return userService.getDecoration(requestModel);	
	}
	
	@PostMapping("/save-decoration")	
	public ResponseEntity<ResponseModel> saveDecoration(@RequestBody RequestModel requestModel)
	{
		return userService.saveDecoration(requestModel);	
	}
	
	@PostMapping("/get-bookingDetails")	
	public ResponseEntity<ResponseModel> getBookingDetails(@RequestBody RequestModel requestModel)
	{
		return userService.getBookingDetails(requestModel);	
	}
	
	@PostMapping("/upload-paymentProof")	
	public ResponseEntity<ResponseModel> uploadPaymentProof(@ModelAttribute RequestModel requestModel)
	{
		return userService.uploadPaymentProof(requestModel);	
	}
	
	
	
	
	
}
