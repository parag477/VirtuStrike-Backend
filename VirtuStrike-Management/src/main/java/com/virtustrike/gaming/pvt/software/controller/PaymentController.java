package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

//    @Autowired
//    private PaymentService paymentService;
//
//    // Create Razorpay order based on player count
//    @PostMapping("/create")
//    public Map<String, Object> createOrder(
//            @RequestParam("bookingId") Integer bookingId,
//            @RequestParam("players") Integer players
//    ) throws Exception {
//        return paymentService.createRazorpayOrder(bookingId, players);
//    }
//
//    // Save payment status after success
//    @PostMapping("/success")
//    public String paymentSuccess(
//            @RequestParam String razorpayPaymentId,
//            @RequestParam String razorpayOrderId,
//            @RequestParam Integer bookingId
//    ) {
////        paymentService.savePaymentInfo(razorpayPaymentId, razorpayOrderId, bookingId);
////        return "Payment successful and saved!";
	// }
}