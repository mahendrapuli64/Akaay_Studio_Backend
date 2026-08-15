package com.studio.ASP.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.services.UserService;

@RestController
@RateLimiter(name = "apiLimiter", fallbackMethod = "rateLimitFallback")
public class UserController {

	private static final Logger log = LoggerFactory.getLogger(UserController.class);

	@Autowired
	private UserService userService;

	@PostMapping("/menuitems")
	public ResponseEntity<ResponseModel> getMenus() {
		log.info("API called: Fetch menu items");
		return userService.getAllMenus();
	}

	@PostMapping("/homeimages")
	public ResponseEntity<ResponseModel> getHomeImages() {
		log.info("API called: Fetch home images");
		return userService.getHomeImages();
	}

	@PostMapping("/homeservicecard")
	public ResponseEntity<ResponseModel> getHomeServiceCard() {
		log.info("API called: Fetch home service cards");
		return userService.getHomeServiceCard();
	}

	@PostMapping("/saveuserdetails")
	public ResponseEntity<ResponseModel> saveUserDetails(@RequestBody RequestModel requestModel) {

		log.info("API called: Save Booking  details");
		return userService.saveUserDetails(requestModel);
	}

    @PostMapping("/save-booking-date")
    public ResponseEntity<ResponseModel> saveBookingDate(@RequestBody RequestModel requestModel)
    {
        log.info("API Called : Save Booking Date");
        return userService.saveBookingDate(requestModel);
    }

    @PostMapping("/savetheatre")
    public ResponseEntity<ResponseModel> saveTheatre(@RequestBody RequestModel requestModel)
    {
        log.info("API Called : Save Booking Date");
        return userService.saveTheatre(requestModel);
    }

	@PostMapping("/getpackages")
	public ResponseEntity<ResponseModel> getALLTheatersDetails(@RequestBody RequestModel requestModel) {
		log.info("API called: Fetch packages");
		return userService.getALLTheatersDetails(requestModel);
	}

	@PostMapping("/get-occasion")
	public ResponseEntity<ResponseModel> getOccasions() {
		log.info("API called: Fetch occasions");
		return userService.getOccasions();
	}

	@PostMapping("/save-occasion")
	public ResponseEntity<ResponseModel> saveOccasions(@RequestBody RequestModel requestModel) {

		log.info("API called: Save occasion");
		return userService.saveOccasions(requestModel);
	}

	@PostMapping("/get-decoration")
	public ResponseEntity<ResponseModel> getDecoration(@RequestBody RequestModel requestModel) {

		log.info("API called: Fetch decorations");
		return userService.getDecoration(requestModel);
	}

	@PostMapping("/save-decoration")
	public ResponseEntity<ResponseModel> saveDecoration(@RequestBody RequestModel requestModel) {

		log.info("API called: Save decoration");
		return userService.saveDecoration(requestModel);
	}

	@PostMapping("/get-bookingDetails")
	public ResponseEntity<ResponseModel> getBookingDetails(@RequestBody RequestModel requestModel) {

		log.info("API called: Fetch booking details");
		return userService.getBookingDetails(requestModel);
	}

	@PostMapping("/upload-paymentProof")
	public ResponseEntity<ResponseModel> uploadPaymentProof(@ModelAttribute RequestModel requestModel) {

		log.info("API called: Upload payment proof");
		return userService.uploadPaymentProof(requestModel);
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
