package com.studio.ASP.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.services.PayementService;

@RestController
@RateLimiter(name = "apiLimiter", fallbackMethod = "rateLimitFallback")
public class PaymentController {

	private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

	@Autowired
	private PayementService paymentService;

	@PostMapping("/customer/create-order")
	public ResponseEntity<ResponseModel> createOrder(@RequestBody RequestModel requestModel) {

		log.info("API called: Create payment order");
		return paymentService.createOrder(requestModel);
	}

	@PostMapping("/customer/verify-payment")
	public ResponseEntity<ResponseModel> verifyOrderPayment(@RequestBody RequestModel requestModel) {

		log.info("API called: Verify payment order");
		return paymentService.verifyPaymentOrder(requestModel);
	}

    public ResponseEntity<ResponseModel> rateLimitFallback(Throwable ex) {

        ResponseModel resp = new ResponseModel();
        resp.setStatusCode(429);
        resp.setStatusMessage("Too many requests. Please try again later.");

        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(resp);
    }
}
