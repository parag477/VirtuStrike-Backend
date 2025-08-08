package com.virtustrike.gaming.pvt.software.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.request.AdminCashBookingRequest;
import com.virtustrike.gaming.pvt.software.model.response.AdminCashBookingResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.AdminCashBookingService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/admin/cash-bookings")
public class AdminCashBookingController {

	@Autowired
	private AdminCashBookingService adminbookingService;

	@Operation(summary = "Add a cash booking manually", description = "Allows admin to add a booking for walk-in users with cash payment.")
	@PostMapping(value = "/add", consumes = "application/json", produces = "application/json")
	public RestResponse addBooking(@RequestBody AdminCashBookingRequest adminCashBookingRequest) {
		AdminCashBookingResponseModel response = adminbookingService.addBooking(adminCashBookingRequest);
		return RestResponse.build().withSuccess("Booking created successfully.").withData(response);
	}

	@Operation(summary = "Get all cash bookings", description = "Returns a list of all manually created cash bookings.")
	@GetMapping(value = "/all", produces = "application/json")
	public RestResponse getAllBookings() {
		List<AdminCashBookingResponseModel> allBookings = adminbookingService.findAllBookings();
		return RestResponse.build().withSuccess().withData(allBookings);
	}

	@Operation(summary = "Get a single booking by ID", description = "Returns details of a single booking by its ID.")
	@GetMapping(value = "/{id}", produces = "application/json")
	public RestResponse getBookingById(@PathVariable int id) {
		AdminCashBookingResponseModel booking = adminbookingService.findBookingById(id);
		return RestResponse.build().withSuccess().withData(booking);
	}
}