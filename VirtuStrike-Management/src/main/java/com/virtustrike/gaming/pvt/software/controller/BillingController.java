package com.virtustrike.gaming.pvt.software.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.virtustrike.gaming.pvt.software.entity.BookingDetail;

import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.service.EmailService;
import com.virtustrike.gaming.pvt.software.service.PdfGeneratorService;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    @Autowired
    private BookingDetailRepo bookingRepo;

    @Autowired
    private PdfGeneratorService pdfService;

    @Autowired
    private EmailService emailService;

    // Send Invoice
    @PostMapping("/send-invoice/{bookingId}")
    public String sendInvoice(@PathVariable int bookingId) {
        BookingDetail booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        byte[] pdf = pdfService.generateInvoiceFromBooking(booking);
        String email = booking.getUser().getEmail();

        emailService.sendInvoiceEmail(email, "Your VirtuStrike Invoice", "Your invoice is attached.", pdf);
        return "Invoice sent to " + email;
    }
}