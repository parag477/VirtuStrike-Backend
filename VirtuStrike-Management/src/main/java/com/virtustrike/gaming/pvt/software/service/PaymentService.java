package com.virtustrike.gaming.pvt.software.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Payment;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.PaymentRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Service
public class PaymentService {

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private BookingDetailRepo bookingDetailRepo;

	@Autowired
	private PaymentRepo paymentRepo;

	@Value("${razorpay.key_id}")
	private String keyId;

	@Value("${razorpay.key_secret}")
	private String keySecret;

	// Create Razor-pay Order
	public Map<String, Object> createRazorpayOrder(int bookingDetailId) throws RazorpayException {
		BookingDetail detail = bookingDetailRepo.findById(bookingDetailId)
				.orElseThrow(() -> new RuntimeException("Booking detail not found"));

		BigDecimal totalPrice = BigDecimal.valueOf(detail.getTotalPrice());
		int amount = totalPrice.multiply(BigDecimal.valueOf(100)).intValue();

		RazorpayClient client = new RazorpayClient(keyId, keySecret);

		JSONObject options = new JSONObject();
		options.put("amount", amount);
		options.put("currency", "INR");
		options.put("receipt", "order_rcpt_" + System.currentTimeMillis());
		options.put("payment_capture", 1);

		Order order = client.orders.create(options);

		return Map.of("orderId", order.get("id"), "amount", order.get("amount"), "currency", order.get("currency"),
				"keyId", keyId, "bookingDetailId", bookingDetailId);
	}

	public ResponseEntity<?> processSuccessfulPayment(Map<String, Object> payload) {
		try {
			String razorpayPaymentId = (String) payload.get("razorpay_payment_id");

			if (!payload.containsKey("bookingDetailId")) {
				return ResponseEntity.badRequest().body(Map.of("error", "Missing bookingDetailId in payload"));
			}

			Integer bookingDetailId = Integer.parseInt(payload.get("bookingDetailId").toString());

			BookingDetail detail = bookingDetailRepo.findById(bookingDetailId)
					.orElseThrow(() -> new RuntimeException("Booking detail not found"));

			// Get the user from booking detail
			User user = userRepo.findById(detail.getUser().getId())
					.orElseThrow(() -> new RuntimeException("User not found"));

			// Now set all payment fields
			Payment payment = new Payment();
			payment.setTransactionId(razorpayPaymentId);
			payment.setAmount(detail.getTotalPrice());
			payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
			payment.setPaidAt(new Date());
			payment.setPaymentMethod("RAZORPAY");
			payment.setBookingDetail(detail);
			payment.setUser(user);

			Payment savedPayment = paymentRepo.save(payment);

			return ResponseEntity.ok(Map.of("status", "success", "transactionId", savedPayment.getTransactionId(),
					"amount", savedPayment.getAmount()));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
		}
	}
}