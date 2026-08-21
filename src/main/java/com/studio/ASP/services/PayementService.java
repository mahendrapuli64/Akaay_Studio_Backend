package com.studio.ASP.services;

import java.util.HexFormat;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.studio.ASP.controller.UserController;
import com.studio.ASP.entity.Booking;
import com.studio.ASP.entity.OrderPayment;
import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.repository.BookingRepo;
import com.studio.ASP.repository.OrderGatewayRepo;
import com.studio.ASP.repository.PayementRepo;
import com.studio.ASP.util.BookingUtil;

import jakarta.transaction.Transactional;

@Service
public class PayementService {

	private static final Logger log = LoggerFactory.getLogger(PayementService.class);

	private String razorPayKey;

	private String razorPaySecret;

	@Autowired
	private BookingUtil bookingGenerator;

	@Autowired
	private OrderGatewayRepo orderRepo;

	@Autowired
	private BookingRepo bookingRepo;

	@Autowired
	private Environment environment;
	
	@Autowired
	private PayementRepo paymentRepo;

	public void loadKeys() {

//		this.razorPayKey = environment.getProperty("razorpay.key.id");
//		this.razorPaySecret = environment.getProperty("razorpay.key.secret");
//		prod
//		this.razorPayKey ="rzp_live_TICOzD0LJz63AD";
//		this.razorPaySecret ="EDJ7oBuJBwLb7OIbwJLLj02F";

        //		local
		this.razorPayKey ="rzp_test_RdGceREXIDc7V7";
		this.razorPaySecret ="wx31bobN1VfjQjQOGG9NIpTW";

		System.out.println("Loaded Razorpay Key: " + razorPayKey);
		System.out.println("Loaded Razorpay Secret: " + razorPaySecret);
	}

	/**
	 * Create Razorpay Order and save details in the database.
	 */
	public ResponseEntity<ResponseModel> createOrder(RequestModel booking) {
		log.info(
				"=========== Service | createOrder | create the order Id for the Razorpay ===========================");
		ResponseModel resp = new ResponseModel();
		loadKeys();
		try {
			// ✅ Validate input
			if (booking.getAdvanceAmount() == null || booking.getBookingId() == null) {
				resp.setStatusCode(400);
				resp.setStatusMessage("Invalid booking details");
				return ResponseEntity.badRequest().body(resp);
			}

			// ✅ Create order request JSON
			JSONObject orderReq = new JSONObject();
			double amount = Double.parseDouble(booking.getAdvanceAmount());
			long processAmount = Math.round(amount * 100);
			orderReq.put("amount", processAmount);
			orderReq.put("currency", "INR");
			orderReq.put("receipt", bookingGenerator.generateReceiptId());

			// ✅ Initialize Razorpay client
			RazorpayClient razorpayClient = new RazorpayClient(razorPayKey, razorPaySecret);

			// ✅ Create order on Razorpay
			Order razorPayOrder = razorpayClient.orders.create(orderReq);

			// ✅ Save order details in database
			OrderPayment userOrder = new OrderPayment();
			userOrder.setBookingId(booking.getBookingId());
			userOrder.setRazorPayOrderId(razorPayOrder.get("id"));
			userOrder.setRazorPayStatus(razorPayOrder.get("status")); // use correct column mapping
			userOrder.setAdvanceAmount(String.valueOf(processAmount));
			userOrder.setStatus("CREATED");

			System.out.print(" order details === " + razorPayOrder);

			orderRepo.save(userOrder);
			
			com.studio.ASP.entity.Payment payment = new com.studio.ASP.entity.Payment();
			payment.setBookingId(booking.getBookingId());
			payment.setTotalAmount(booking.getTotalAmount());
			payment.setAdvanceAmount(booking.getAdvanceAmount());
			payment.setBalanceAmount(booking.getBalancedAmount());
			paymentRepo.save(payment);

			// ✅ Prepare success response
			resp.setStatusCode(200);
			resp.setOrderId(userOrder.getRazorPayOrderId());
			resp.setPublicKey(razorPayKey);
			resp.setStatusMessage("Order created successfully");
			resp.setData(razorPayOrder.toString()); // optional: send order JSON back to client

			return ResponseEntity.ok(resp);

		} catch (RazorpayException e) {
			e.printStackTrace();
			log.info("RazorpayException === " + e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Razorpay API error: ");
			return ResponseEntity.status(500).body(resp);

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured == " + e.getMessage());
			resp.setStatusCode(500);
			resp.setStatusMessage("Internal server error: ");
			return ResponseEntity.status(500).body(resp);
		}
	}

    @Transactional
    public ResponseEntity<ResponseModel> verifyPaymentOrder(RequestModel requestModel) {
        log.info("=========== verifyPaymentOrder Started ===========");
        ResponseModel resp = new ResponseModel();
        loadKeys();
        try {
            // Validate Request
            if (requestModel.getRazorpayOrderId() == null
                    || requestModel.getRazorpayPaymentId() == null
                    || requestModel.getRazorpaySignature() == null
                    || requestModel.getBookingId() == null) {

                resp.setStatusCode(400);
                resp.setStatusMessage("Invalid Request");
                return ResponseEntity.badRequest().body(resp);
            }
            // Verify Signature
            String payload = requestModel.getRazorpayOrderId() + "|" + requestModel.getRazorpayPaymentId();
            String generatedSignature = hmacSHA256(payload, razorPaySecret);
            if (!generatedSignature.equals(requestModel.getRazorpaySignature())) {
                resp.setStatusCode(400);
                resp.setStatusMessage("Invalid Razorpay Signature");
                return ResponseEntity.badRequest().body(resp);
            }
            // Fetch payment from Razorpay
            RazorpayClient razorpayClient = new RazorpayClient(razorPayKey, razorPaySecret);
            Payment payment = razorpayClient.payments.fetch(requestModel.getRazorpayPaymentId());
            String paymentStatus = payment.get("status");
            log.info("Payment Status : {}", paymentStatus);
            // Update Order Payment
            OrderPayment orderPayment = orderRepo.findTopByBookingIdOrderByIdDesc(requestModel.getBookingId());
            if (orderPayment != null) {
                orderPayment.setRazorPayStatus(paymentStatus);
                orderRepo.save(orderPayment);
            }
            if ("captured".equalsIgnoreCase(paymentStatus)) {
                Booking booking = bookingRepo.findByBookingId(requestModel.getBookingId());
                if (booking == null) {
                    resp.setStatusCode(404);
                    resp.setStatusMessage("Booking Not Found");
                    return ResponseEntity.status(404).body(resp);
                }
                booking.setBookingStatus("1");
                bookingRepo.save(booking);
                resp.setStatusCode(200);
                resp.setStatusMessage("Payment Verified Successfully");
                return ResponseEntity.ok(resp);
            }
            resp.setStatusCode(400);
            resp.setStatusMessage("Payment Not Captured");
            return ResponseEntity.badRequest().body(resp);
        } catch (RazorpayException e) {
            log.error("Razorpay Error", e);
            resp.setStatusCode(500);
            resp.setStatusMessage("Razorpay Error");
            return ResponseEntity.internalServerError().body(resp);
        } catch (Exception e) {
            log.error("Verify Payment Error", e);
            resp.setStatusCode(500);
            resp.setStatusMessage(e.getMessage());
            return ResponseEntity.internalServerError().body(resp);
        }
    }

	private String hmacSHA256(String data, String secret) throws Exception {
		Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
		SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
		sha256_HMAC.init(secret_key);
		byte[] hash = sha256_HMAC.doFinal(data.getBytes());
		return HexFormat.of().formatHex(hash).toLowerCase();
	}
}
