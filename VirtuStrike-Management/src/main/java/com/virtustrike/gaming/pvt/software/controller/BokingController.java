package com.virtustrike.gaming.pvt.software.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.request.AddBokingModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.BookingService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import lombok.extern.java.Log;

@Log
@Controller
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/boking")
public class BokingController {

	private final Logger LOGGER = LoggerFactory.getLogger(BokingController.class);

	@Autowired
	private BookingService bokingService;

	@PostMapping
	public RestResponse addBooking(@RequestBody AddBokingModelRequest request) {
		try {

			BookingdetailResponseModel response = bokingService.addBooking(request);
			return RestResponse.build().withError("Booking created successfully.").withData(response);

		} catch (IllegalArgumentException e) {
			return RestResponse.build().withError(e.getMessage());
		} catch (Exception e) {
			return RestResponse.build().withError("Failed to create booking: " + e.getMessage());
		}
	}

//	@PostMapping( value = "/addBoking", consumes = "application/json", produces = "application/json")
//	public ResponseEntity<Map<String, Object>> signup(@RequestBody AddBokingModelRequest addBokingModelRequest) {
//		
//		
//		try {
//			 bokingService.addBooking(addBokingModelRequest);
//			
//			
//			
//			return ResponseEntity.ok(RestResponce.build().data(addBokingModelRequest).success(200)
//					.message(" boking Created Successfully").getResponse());
//		} catch (Exception e) {
//			LOGGER.error("Error during Boking {}", e.getMessage(), e);
//
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//					.body(RestResponce.build().error(404).message(" Boking  failed").getResponse());
//		}
//	}
//	
//	@RequestMapping(method = RequestMethod.GET, value = "/getAllBokings", produces = "application/json")
//	public ResponseEntity<Map<String, Object>> getAllBookings(
//	        @RequestParam("page") Integer page,
//	        @RequestParam("size") Integer size) {
//
//	    try {
//	        List<BokingResponseModel> bookings = bokingService.getAllBookings(page, size);
//
//	        return ResponseEntity.ok(RestResponce.build()
//	            .data(bookings)
//	            .success(200)
//	            .message("Bookings fetched successfully")
//	            .getResponse());
//
//	    } catch (Exception e) {
//	        LOGGER.error("Error fetching bookings: {}", e.getMessage(), e);
//	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//	            .body(RestResponce.build()
//	                .error(500)
//	                .message("Failed to fetch bookings")
//	                .getResponse());
//	    }
//	}
}