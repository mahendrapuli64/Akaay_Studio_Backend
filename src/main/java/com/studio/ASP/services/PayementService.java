package com.studio.ASP.services;

import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.studio.ASP.entity.Booking;
import com.studio.ASP.entity.OrderPayment;
import com.studio.ASP.model.RequestModel;
import com.studio.ASP.model.ResponseModel;
import com.studio.ASP.repository.BookingRepo;
import com.studio.ASP.repository.OrderGatewayRepo;
import com.studio.ASP.util.BookingUtil;

import jakarta.transaction.Transactional;

@Service
public class PayementService {  // ✅ Corrected class name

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
    
    public void loadKeys() {

        this.razorPayKey = environment.getProperty("razorpay.key.id");
        this.razorPaySecret = environment.getProperty("razorpay.key.secret");

        System.out.println("Loaded Razorpay Key: " + razorPayKey);
        System.out.println("Loaded Razorpay Secret: " + razorPaySecret);
    }

    /**
     * Create Razorpay Order and save details in the database.
     */
    public ResponseEntity<ResponseModel> createOrder(RequestModel booking) {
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
            
            System.out.print(" order details === "+razorPayOrder);

            orderRepo.save(userOrder);

            // ✅ Prepare success response
            resp.setStatusCode(200);
            resp.setOrderId(userOrder.getRazorPayOrderId());
            resp.setPublicKey(razorPayKey);
            resp.setStatusMessage("Order created successfully");
            resp.setData(razorPayOrder.toString()); // optional: send order JSON back to client

            return ResponseEntity.ok(resp);

        } catch (RazorpayException e) {
            e.printStackTrace();
            resp.setStatusCode(500);
            resp.setStatusMessage("Razorpay API error: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatusCode(500);
            resp.setStatusMessage("Internal server error: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @Transactional
	public ResponseEntity<ResponseModel> verifyPaymentOrder(RequestModel requestModel) {
        ResponseModel resp = new ResponseModel();
        loadKeys();
        try {
            // ✅ Validate input
            if (requestModel.getRazorpayOrderId() == null || requestModel.getRazorpayPaymentId() == null || requestModel.getRazorpaySignature() == null || requestModel.getBookingId() == null) {
                resp.setStatusCode(400);
                resp.setStatusMessage("Invalid booking details");
                return ResponseEntity.badRequest().body(resp);
            }
            
            String payload = requestModel.getRazorpayOrderId() + "|" + requestModel.getRazorpayPaymentId();
            String generatedSignature = hmacSHA256(payload, razorPaySecret);

            if (!generatedSignature.equals(requestModel.getRazorpaySignature())) {
            	resp.setStatusCode(400);
                resp.setStatusMessage("Invalid signatures details");
                return ResponseEntity.status(400).body(resp);
            }
            
            RazorpayClient razorpayClient = new RazorpayClient(razorPayKey, razorPaySecret);
            Payment payment = razorpayClient.payments.fetch(requestModel.getRazorpayPaymentId());

            String paymentStatus = payment.get("status");  // can be created, authorized, captured, refunded, failed

            if ("captured".equals(paymentStatus)) {
            	Booking booking = bookingRepo.findByBookingId(requestModel.getBookingId());
            	booking.setBookingStatus("1");
            	bookingRepo.save(booking);
                resp.setStatusCode(200);
                resp.setStatusMessage("payment done sucessfully");
                return ResponseEntity.ok(resp);
            } else {
            	 resp.setStatusCode(100);
                 resp.setStatusMessage("failed payment ");
                 return ResponseEntity.status(400).body(resp);
            }

        } catch (RazorpayException e) {
            e.printStackTrace();
            resp.setStatusCode(500);
            resp.setStatusMessage("Razorpay API error: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatusCode(500);
            resp.setStatusMessage("Internal server error: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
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
