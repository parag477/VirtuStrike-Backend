//package com.virtustrike.gaming.pvt.software.controller;
//
//import com.virtustrike.gaming.pvt.software.model.request.AddBokingModelRequest;
//import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
//import com.virtustrike.gaming.pvt.software.response.RestResponse;
//import com.virtustrike.gaming.pvt.software.service.BookingService;
//
//import io.swagger.v3.oas.annotations.Operation;
//import lombok.extern.slf4j.Slf4j;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//
//@Slf4j
//@CrossOrigin(origins = "*")
//@RestController
//@RequestMapping("/booking")
//public class BookingController {
//
//	@Autowired
//	private BookingService bookingService;
//
//	// ADD BOOKING
//	@Operation(summary = "Create a new booking", description = "Adds a new booking using the provided request details")
//	@PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//	public RestResponse addBooking(@RequestBody AddBokingModelRequest request) {
//		log.info("Add booking request received: {}", request);
//
//		try {
//			BookingdetailResponseModel response = bookingService.addBooking(request);
//			return RestResponse.build().withSuccess("Booking created successfully.").withData(response);
//
//		} catch (IllegalArgumentException e) {
//			log.warn("Booking creation failed: {}", e.getMessage());
//			return RestResponse.build().withError(e.getMessage());
//
//		} catch (Exception e) {
//			log.error("Unexpected error during booking creation: {}", e.getMessage(), e);
//			return RestResponse.build().withError("Failed to create booking: " + e.getMessage());
//		}
//	}
//}