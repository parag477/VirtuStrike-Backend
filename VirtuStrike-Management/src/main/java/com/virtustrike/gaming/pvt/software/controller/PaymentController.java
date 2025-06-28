package com.virtustrike.gaming.pvt.software.controller;

import com.razorpay.Order;
import com.virtustrike.gaming.pvt.software.service.PaymentService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
//@CrossOrigin(origins = "*")
public class PaymentController {

	private final PaymentService paymentService;

	@Value("${razorpay.key_id}")
	private String keyId;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	// Create Razorpay Order
	@PostMapping("/create")
	public ResponseEntity<?> createOrder(@RequestParam int bookingDetailId) {
		try {
			Map<String, Object> order = paymentService.createRazorpayOrder(bookingDetailId);
			return ResponseEntity.ok(order);
		} catch (Exception e) {
			e.printStackTrace(); // ✅ See full error in console
			return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
		}
	}
	
	@PostMapping("/success")
	 public ResponseEntity<?> paymentSuccess(@RequestBody Map<String, Object> payload) {
		return paymentService.processSuccessfulPayment(payload)  ;
	}


}