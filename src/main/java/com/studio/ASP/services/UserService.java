package com.studio.ASP.services;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;

public interface UserService {

	public ResponseEntity<ResponseModel> saveUserDetails(@RequestBody RequestModel requestmodel);

	public ResponseEntity<ResponseModel> getALLTheatersDetails(RequestModel requestModel);

	public ResponseEntity<ResponseModel> getAllMenus();
	
	public ResponseEntity<ResponseModel> getHomeImages();
	
	public ResponseEntity<ResponseModel> getHomeServiceCard();

	public ResponseEntity<ResponseModel> saveOccasions(RequestModel requestModel);

	public ResponseEntity<ResponseModel> getOccasions();

	public ResponseEntity<ResponseModel> getDecoration(RequestModel requestModel);

	public ResponseEntity<ResponseModel> saveDecoration(RequestModel requestModel);

	public ResponseEntity<ResponseModel> getBookingDetails(RequestModel requestModel);

	public ResponseEntity<ResponseModel> uploadPaymentProof(RequestModel requestModel);

	public ResponseEntity<ResponseModel> adminLogin(RequestModel requestModel);

	public ResponseEntity<ResponseModel> bookDetails(RequestModel requestModel);

	public ResponseEntity<ResponseModel> updateBookedDetailsStatus(RequestModel requestModel);

	public ResponseEntity<ResponseModel> updateBookedDetailsOfflineStatus(RequestModel requestModel);

    ResponseEntity<ResponseModel> saveBookingDate(RequestModel requestModel);

    ResponseEntity<ResponseModel> saveTheatre(RequestModel requestModel);
}
