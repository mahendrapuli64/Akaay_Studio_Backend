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
import com.studio.ASP.services.UserService;

@RestController
@RateLimiter(name = "apiLimiter", fallbackMethod = "rateLimitFallback")
public class AdminController {

	private static final Logger log = LoggerFactory.getLogger(AdminController.class);

	@Autowired
	private UserService userService;

	@PostMapping("/admin-login")
	public ResponseEntity<ResponseModel> adminLogin(@RequestBody RequestModel requestModel) {

		log.info("API called: Admin login");
		return userService.adminLogin(requestModel);
	}

	@PostMapping("/admin-details")
	public ResponseEntity<ResponseModel> adminDetails(@RequestBody RequestModel requestModel) {

		log.info("API called: Fetch admin booking details");
		return userService.bookDetails(requestModel);
	}

	@PostMapping("/update-booked-details")
	public ResponseEntity<ResponseModel> updateBookedDetailsStatus(@RequestBody RequestModel requestModel) {

		log.info("API called: Update booked details status");
		return userService.updateBookedDetailsStatus(requestModel);
	}
	
	@PostMapping("/offlineBooking")
	public ResponseEntity<ResponseModel> offlineBooking(@RequestBody RequestModel requestModel) {

		log.info("API called: Offline Booking details status");
		return userService.updateBookedDetailsOfflineStatus(requestModel);
	}

    public ResponseEntity<ResponseModel> rateLimitFallback(
            RequestModel requestModel,
            Throwable ex) {

        ResponseModel resp = new ResponseModel();

        resp.setStatusCode(429);
        resp.setStatusMessage("Too many requests. Please try again later.");

        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(resp);
    }
}
