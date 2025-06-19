package com.virtustrike.gaming.pvt.software.service;

import com.razorpay.*;
import com.virtustrike.gaming.pvt.software.entity.Boking;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Payment;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.PaymentRepo;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PaymentService {

	@Autowired
	private BookingDetailRepo bookingDetailRepo;

	@Autowired
	private PaymentRepo paymentRepo;

//    public Map<String, Object> createRazorpayOrder(Integer bookingId, Integer players) throws Exception {
//        // Amount calculation logic (e.g. ₹200/player)
//        int amountPerPlayer = 200;
//        int totalAmount = players * amountPerPlayer;
//
//        RazorpayClient client = new RazorpayClient("rzp_test_YourKey", "YourSecret");
//
//        JSONObject orderRequest = new JSONObject();
//        orderRequest.put("amount", totalAmount * 100); // in paise
//        orderRequest.put("currency", "INR");
//        orderRequest.put("receipt", "booking_rcptid_" + bookingId);
//
//        Order order = client.orders.create(orderRequest);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("orderId", order.get("id"));
//        response.put("amount", totalAmount * 100);
//        response.put("bookingId", bookingId);
//        response.put("currency", "INR");
//        response.put("razorpayKey", "rzp_test_YourKey");
//
//        return response;
//    }
//
//    public void savePaymentInfo(String razorpayPaymentId, String razorpayOrderId, Integer bookingId) {
//        BookingDetail booking = bookingDetailRepo.findById(bookingId).orElse(null);
//        if (booking != null) {
//            Payment payment = new Payment();
//            payment.setTransectionId(razorpayPaymentId);
//            payment.setPaymentMethod("RAZORPAY");
//
//            Payment savedPayment = paymentRepo.save(payment);
//
//            // Create Boking and link both
//            Boking boking = new Boking();
//            boking.setBookingDetail(booking);
//            boking.setPayment(savedPayment);
//
//        //    booking.setPayment(savedPayment); // optional, if relationship exists
//            bookingDetailRepo.save(booking);
//        }
//    }
}