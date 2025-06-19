package com.virtustrike.gaming.pvt.software.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.BookingdetailSerive;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.java.Log;
import lombok.extern.log4j.Log4j2;

@CrossOrigin
@RestController

@RequestMapping("/admin/BookingDetails")
@Log4j2
public class BookingDetailsController {

    @Autowired
    private BookingdetailSerive bookingService;
	
    @GetMapping("/filter")
    public RestResponse getFilteredBookings(
        @RequestParam(required = false) Integer centerId, 
        @Parameter(description = "Slot date in yyyy-MM-dd format", example = "2025-06-12")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate slotDate,
        @RequestParam(required = false) PaymentStatus paymentStatus,
        @RequestParam(defaultValue = "0") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(defaultValue = "bookingDate") String sortBy) {
        log.info("Filtering bookings with centerId={}, slotDate={}, paymentStatus={}, page={}, size={}",
            centerId, slotDate, paymentStatus, page, size);
        try {
            List<BookingdetailResponseModel> bookings = bookingService.filterBookings(centerId, slotDate, paymentStatus, page, size, sortBy);
            if (bookings.isEmpty()) {
                return RestResponse.build().withError("No bookings found matching the filter criteria.");
            }
            return RestResponse.build()
                .withSuccess("Filtered booking list fetched successfully.")
                .withPageNumber(page)
                .withPageSize(size)
                .withData(bookings);
        } catch (Exception e) {
            log.error("Error while filtering bookings: {}", e.getMessage(), e);
            return RestResponse.build().withError("An error occurred while fetching filtered bookings.");
        }
    }
    
    @GetMapping("/allBooking")
    public RestResponse getallbooking(@RequestParam("page") Integer page, @RequestParam("size") Integer size) {
    	log.info("all booking fetch: {}",page,size);
    	try {
    		List<BookingdetailResponseModel> booking = bookingService.allBooking(page,size);
    		return RestResponse.build().withSuccess("booking Found successfully ").withData(booking);
    	}catch (Exception e) {
    		log.error("Failed to fetch booking: " + e.getMessage());
			return RestResponse.build().withError(e.getMessage());	
    	}	    	
    }
}