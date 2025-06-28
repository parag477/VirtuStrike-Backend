package com.virtustrike.gaming.pvt.software.service;

import com.mysql.cj.log.Log;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.virtustrike.gaming.pvt.software.entity.Boking;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Payment;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.response.BokingResponseModel;

import com.virtustrike.gaming.pvt.software.repo.BokingRepo;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.PaymentRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;

import lombok.extern.slf4j.Slf4j;

import java.lang.System.Logger;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;

import org.hibernate.validator.internal.util.logging.LoggerFactory;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
//@Service
//public class PaymentService {
//
//    @Value("${razorpay.key_id}")
//    private String keyId;
//
//    @Value("${razorpay.key_secret}")
//    private String keySecret;
//
//    @Autowired
//    private PaymentRepo paymentRepo;
//
//    @Autowired
//    private BokingDetailRepo bokingDetailRepo;
//
//    @Autowired
//    private BokingRepo bokingRepo;
//
//    @Autowired
//    private UserRepo userRepo;
//    
//  //  private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
//
//
//    // ===================== CREATE ORDER =====================
////    public Map<String, Object> createRazorpayOrder(int players, String email, String keyId) throws RazorpayException {
////        RazorpayClient client = new RazorpayClient(this.keyId, this.keySecret);
////
////        int amount = players * 10000; // ₹100.00 per player, in paisa
////
////        JSONObject options = new JSONObject();
////        options.put("amount", amount);
////        options.put("currency", "INR");
////        options.put("receipt", "order_rcptid_" + System.currentTimeMillis());
////        options.put("payment_capture", 1);
////
////        Order order = client.orders.create(options);
////
////        Map<String, Object> response = new HashMap<>();
////        response.put("id", order.get("id"));
////        response.put("amount", order.get("amount"));
////        response.put("currency", order.get("currency"));
////        response.put("key", keyId);
////        return response;
////    }
//
//    
//    public Map<String, Object> createRazorpayOrder(int bookingDetailId, int updatedPlayers) throws RazorpayException {
//        // 1. Fetch booking detail
//        BokingDetail detail = bokingDetailRepo.findById(bookingDetailId)
//            .orElseThrow(() -> new RuntimeException("Booking detail not found"));
//
//        // 2. Update players and recalculate total price
//        detail.setPlayers(updatedPlayers);
//        double perPlayerPrice = detail.getPrice(); // assuming price per player is stored
//        BigDecimal totalPrice = BigDecimal.valueOf(perPlayerPrice).multiply(BigDecimal.valueOf(updatedPlayers));
//        detail.setTotalPrice(totalPrice);
//        bokingDetailRepo.save(detail);
//
//        // 3. Create Razorpay order
//        RazorpayClient client = new RazorpayClient(this.keyId, this.keySecret);
//        int amountInPaise = totalPrice.multiply(BigDecimal.valueOf(100)).intValue(); // in paise
//
//        JSONObject options = new JSONObject();
//        options.put("amount", amountInPaise);
//        options.put("currency", "INR");
//        options.put("receipt", "order_rcptid_" + System.currentTimeMillis());
//        options.put("payment_capture", 1);
//
//        Order order = client.orders.create(options);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("id", order.get("id"));
//        response.put("amount", order.get("amount"));
//        response.put("currency", order.get("currency"));
//        response.put("key", keyId);
//        response.put("bookingDetailId", bookingDetailId); // return for tracking
//        return response;
//    }
//
//    // ===================== PROCESS SUCCESS =====================
//    public ResponseEntity<?> processSuccessfulPayment(Map<String, Object> payload) {
//        try {
//            // Extract payment data from payload
//            String razorpayPaymentId = (String) payload.get("razorpay_payment_id");
//            String email = (String) payload.get("email");
//            String method = (String) payload.getOrDefault("method", "razorpay");
//            BigDecimal amount = new BigDecimal(payload.get("amount").toString()).divide(BigDecimal.valueOf(100));
//            Integer bookingDetailId = Integer.parseInt(payload.get("booking_detail_id").toString());
//            Integer userId = Integer.parseInt(payload.get("user_id").toString());
//
//            // ✅ Save payment info
//            Payment payment = new Payment();
//            payment.setTransactionId(razorpayPaymentId);
//            payment.setPaymentMethod(method);
//            payment.setStatus("SUCCESS");
//            payment.setAmount(amount);
//           // payment.setEmail(email); // Make sure email exists in payment table & entity
//            Payment savedPayment = paymentRepo.save(payment);
//
//            // ✅ Fetch booking detail and user
//            BokingDetail detail = bokingDetailRepo.findById(bookingDetailId)
//                    .orElseThrow(() -> new RuntimeException("Booking detail not found"));
//
//            User user = userRepo.findById(userId)
//                    .orElseThrow(() -> new RuntimeException("User not found"));
//
//            // ✅ Save final booking
//            Boking boking = new Boking();
//            boking.setBokingDetail(detail);
//            boking.setPayment(savedPayment);
//          //  boking.setUser(user); // ensure this field exists in the entity and DB
//            Boking savedBoking = bokingRepo.save(boking);
//
//            // ✅ Fetch game data
//            Game game = detail.getGame(); // Assuming Game is @ManyToOne in BokingDetail
//            
//            log.info("✅ Payment Success:");
//            log.info("User Info: ID={}, Name={}, Email={}, Mobile={}",
//                    user.getId(), user.getFullName(), user.getEmail(), user.getMobileNumber());
//
//            log.info("Game Info: ID={}, Name={}, Price={}, Players={}",
//                    game.getId(), game.getName(), game.getPrice(), game.getPlayers());
//
//            log.info("Booking Details: DateTime={}, Players={}, TotalPrice={}, SlotTime={}",
//                    detail.getDateTime(), detail.getPlayers(), detail.getTotalPrice(), detail.getSlotTime());
//
//            log.info("Payment Info: TxnID={}, Method={}, Status={}, Amount=₹{}",
//                    savedPayment.getTransactionId(), savedPayment.getPaymentMethod(),
//                    savedPayment.getStatus(), savedPayment.getAmount());
//
//
//            // ✅ Build enriched response
//            Map<String, Object> response = new LinkedHashMap<>();
//            response.put("bookingId", savedBoking.getId());
//            response.put("user", Map.of(
//                    "id", user.getId(),
//                    "fullName", user.getFullName(),
//                    "email", user.getEmail(),
//                    "mobile", user.getMobileNumber()
//            ));
//            response.put("game", Map.of(
//                    "id", game.getId(),
//                    "name", game.getName(),
//                    "price", game.getPrice(),
//                    "players", game.getPlayers()
//            ));
//            response.put("bookingDetail", Map.of(
//                    "dateTime", detail.getDateTime(),
//                    "players", detail.getPlayers(),
//                    "totalPrice", detail.getTotalPrice(),
//                    "slotTime", detail.getSlotTime()
//            ));
//            response.put("payment", Map.of(
//                    "transactionId", savedPayment.getTransactionId(),
//                    "method", savedPayment.getPaymentMethod(),
//                    "status", savedPayment.getStatus(),
//                    "amount", savedPayment.getAmount()
//            ));
//
//            log.info("===== Payment Success Data =====");
//            log.info("Booking ID: {}", savedBoking.getId());
//            log.info("User: {} | Email: {}", user.getFullName(), user.getEmail());
//            log.info("Game: {} | Players: {}", game.getName(), game.getPlayers());
//            log.info("Amount Paid: ₹{}", savedPayment.getAmount());
//            log.info("Payment ID: {}", savedPayment.getTransactionId());
//            log.info("=================================");
//
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
//        }
//    }
@Service
public class PaymentService {
	@Autowired
	private BookingDetailRepo detailRepo;

	@Autowired
	private BokingRepo bokingRepo;

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private PaymentRepo paymentRepo;

	@Value("${razorpay.key_id}")
	private String keyId;

	@Value("${razorpay.key_secret}")
	private String keySecret;

	// Create payment order using booking_detail totalPrice
	public Map<String, Object> createRazorpayOrder(int bookingDetailId) throws RazorpayException {
		BookingDetail detail = detailRepo.findById(bookingDetailId)
				.orElseThrow(() -> new RuntimeException("Booking detail not found"));
		BigDecimal totalPrice = detail.getTotalPrice();
		int amount = totalPrice.multiply(BigDecimal.valueOf(100)).intValue();

		Order order = new RazorpayClient(keyId, keySecret).orders
				.create(new JSONObject().put("amount", amount).put("currency", "INR")
						.put("receipt", "order_" + System.currentTimeMillis()).put("payment_capture", true));

		return Map.of("orderId", order.get("id"), "amount", amount, "currency", order.get("currency"), "keyId", keyId,
				"bookingDetailId", bookingDetailId);
	}
	
	


	public ResponseEntity<?> processSuccessfulPayment(Map<String, Object> p) {
	    String razorpayPaymentId = (String) p.get("razorpay_payment_id");
	    String razorpayOrderId = (String) p.get("razorpay_order_id");
	    Integer bookingDetailId = Integer.parseInt(p.get("booking_detail_id").toString());

	    BookingDetail detail = detailRepo.findById(bookingDetailId)
	        .orElseThrow(() -> new RuntimeException("Booking detail not found"));
	    User user = detail.getUser();

	    Payment payment = new Payment();
	    payment.setTransectionId(razorpayPaymentId);
	    payment.setPaymentStatus("SUCCESS");
	    payment.setAmount(detail.getTotalPrice()); // Assuming `setAmount()` exists
	    payment = paymentRepo.save(payment);

	    Boking booking = new Boking();
	    booking.setBookingDetail(detail);
	    booking.setPayment(payment);
	 //   booking.setUser(user);
	    booking = bokingRepo.save(booking);

	    return ResponseEntity.ok(Map.of(
	        "bookingId", booking.getId(),
	        "user", Map.of(
	            "id", user.getId(),
	            "fullName", user.getFullName(),
	            "email", user.getEmail()
	        ),
	        "amount", detail.getTotalPrice()
	    ));
	}
}