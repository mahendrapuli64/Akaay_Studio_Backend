package com.studio.ASP.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.services.PayementService;

@RestController
public class PaymentController {

	@Autowired
	private PayementService paymentService;
	
	@PostMapping("/create-order")	
	public ResponseEntity<ResponseModel> uploadPaymentProof(@RequestBody RequestModel requestModel)
	{
		return paymentService.createOrder(requestModel);	
	}
	
	@PostMapping("/verify-payment")	
	public ResponseEntity<ResponseModel> verifyOrderPayment(@RequestBody RequestModel requestModel)
	{
		return paymentService.verifyPaymentOrder(requestModel);	
	}
	
}
