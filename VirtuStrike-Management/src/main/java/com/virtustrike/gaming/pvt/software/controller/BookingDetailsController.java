package com.virtustrike.gaming.pvt.software.controller;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.model.request.AddBookingModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.BookingdetailSerive;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.log4j.Log4j2;

@CrossOrigin
@RestController
@RequestMapping("/admin/BookingDetails")
@Log4j2
public class BookingDetailsController {

	@Autowired
	private BookingdetailSerive bookingService;

	public BookingDetailsController() {
		System.out.println("BookingDetailsController  service ");
	}

	@Operation(summary = "Create a new booking", description = "Adds a new booking using the provided request details")
	@PreAuthorize("hasRole('USER')")
	@PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse addBooking(@RequestBody AddBookingModelRequest request) {
		log.info("Add booking request received: {}", request);

		try {

			BookingdetailResponseModel response = bookingService.addBooking(request);
			// BookingdetailResponseModel response = (BookingdetailResponseModel)
			// bookingService.addBooking(request);
			return RestResponse.build().withSuccess("Booking created successfully.").withData(response);

		} catch (IllegalArgumentException e) {
			log.warn("Booking creation failed: {}", e.getMessage());
			return RestResponse.build().withError(e.getMessage());

		} catch (Exception e) {
			log.error("Unexpected error during booking creation: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to create booking: " + e.getMessage());
		}
	}

//filter 
//	@Operation(summary = "Filter booking records", description = "Retrieve booking records based on center, slot date, payment status with pagination and sorting.")
//	@GetMapping(value = "/filter", produces = MediaType.APPLICATION_JSON_VALUE)
//	public RestResponse getFilteredBookings(@RequestParam(required = false) Integer centerId,
//			@Parameter(description = "Slot date in yyyy-MM-dd format", example = "2025-06-12") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate slotDate,
//			@RequestParam(required = false) PaymentStatus paymentStatus, @RequestParam(defaultValue = "0") Integer page,
//			@RequestParam(defaultValue = "10") Integer size,
//			@RequestParam(defaultValue = "bookingDate") String sortBy) {
//
//		log.info("Filtering bookings: centerId={}, slotDate={}, paymentStatus={}, page={}, size={}, sortBy={}",
//				centerId, slotDate, paymentStatus, page, size, sortBy);
//		try {
//			List<BookingdetailResponseModel> bookings = bookingService.filterBookings(centerId, slotDate, paymentStatus,
//					page, size, sortBy);
//			long totalRecord = bookingService.countFilteredBookings(centerId, slotDate, paymentStatus);
//
//			if (bookings.isEmpty()) {
//				return RestResponse.build().withError("No bookings found matching the filter criteria.");
//			}
//	
//
//			return RestResponse.build().withSuccess("Filtered booking list fetched successfully.").withPageNumber(page)
//					.withPageSize(size).withData(bookings).withTotalRecords(totalRecord);
//
//		} catch (Exception e) {
//			log.error("Error while filtering bookings: {}", e.getMessage(), e);
//			return RestResponse.build().withError("An error occurred while fetching filtered bookings.");
//		}
//	}

	// Filter By Booking
	@Operation(summary = "Filter booking records", description = "Retrieve booking records based on various filters, with pagination and sorting.")
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping(value = "/filter", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getFilteredBookings(@RequestParam(required = false) Integer centerId,
			@RequestParam(required = false) Integer gameId, @RequestParam(required = false) BookingStatus bookingStatus,
			@RequestParam(required = false) PaymentStatus paymentStatus,
			@Parameter(description = "Slot date in YYYY-MM-dd format", example = "2025-06-12") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate slotDate,
			// @Parameter(description = "Start of booking date range (YYYY-MM-dd)", example
			// = "2025-01-01")
			@Parameter(description = "Start of booking date range (YYYY-MM-dd)") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromBookingDate,
			// @Parameter(description = "End of booking date range (YYYY-MM-dd)", example =
			// "2025-06-30")
			@Parameter(description = "End of booking date range (YYYY-MM-dd)") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date toBookingDate,
			@RequestParam(required = false) String keyword, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "bookingDate") String sortBy) {

		log.info(
				"Filtering bookings with parameters: centerId={}, gameId={}, bookingStatus={}, paymentStatus={}, "
						+ "slotDate={}, fromBookingDate={}, toBookingDate={}, keyword={}, page={}, size={}, sortBy={}",
				centerId, gameId, bookingStatus, paymentStatus, slotDate, fromBookingDate, toBookingDate, keyword, page,
				size, sortBy);

		try {
			// Pass all individual parameters to your service layer
			List<BookingdetailResponseModel> bookings = bookingService.filterBookings(centerId, gameId, bookingStatus,
					paymentStatus, slotDate, fromBookingDate, toBookingDate, keyword, page, size, sortBy);

			long totalRecord = bookingService.countFilteredBookings(centerId, gameId, bookingStatus, paymentStatus,
					slotDate, fromBookingDate, toBookingDate, keyword);

			if (bookings.isEmpty()) {
				return RestResponse.build().withError("No bookings found matching the filter criteria.");
			}

			return RestResponse.build().withSuccess("Filtered booking list fetched successfully.").withPageNumber(page)
					.withPageSize(size).withData(bookings).withTotalRecords(totalRecord);

		} catch (Exception e) {
			log.error("Error while filtering bookings: {}", e.getMessage(), e);
			return RestResponse.build().withError("An error occurred while fetching filtered bookings.");
		}
	}

	// Fetch All Booking
	@Operation(summary = "Fetch all bookings", description = "Retrieve all booking records with pagination support.")
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping(value = "/allBooking", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllBooking(@RequestParam("page") Integer page, @RequestParam("size") Integer size) {

		log.info("Fetching all bookings - Page: {}, Size: {}", page, size);

		if (page == null || page < 0 || size == null || size <= 0) {
			log.warn("Invalid pagination parameters: page={}, size={}", page, size);
			return RestResponse.build().withError("Invalid pagination parameters. Page must be >= 0 and size > 0.");
		}

		try {
			List<BookingdetailResponseModel> bookings = bookingService.allBooking(page, size);
			long totalRecords = bookingService.countAllbookingDetail();

			if (bookings.isEmpty()) {
				log.info("No bookings found for page={} and size={}", page, size);
				return RestResponse.build().withSuccess("No bookings found.").withPageNumber(page).withPageSize(size)
						.withTotalRecords(totalRecords).withData(bookings);
			}

			return RestResponse.build().withSuccess("All bookings fetched successfully.").withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalRecords).withData(bookings);

		} catch (Exception e) {
			log.error("Error fetching bookings: {}", e.getMessage(), e);
			return RestResponse.build()
					.withError("An internal error occurred while fetching bookings. Please try again later.");
		}
	}

	// Get Booking By {ID}
	@Operation(summary = "Fetch booking by ID", description = "Retrieve a booking record by its unique ID.")
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping(value = "/{bookingId}", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getBookingById(@PathVariable("bookingId") Integer bookingId) {
		log.info("Fetching booking with ID: {}", bookingId);

		if (bookingId == null || bookingId <= 0) {
			log.warn("Invalid booking ID provided: {}", bookingId);
			return RestResponse.build().withError("Invalid booking ID. ID must be greater than 0.");
		}

		try {
			BookingdetailResponseModel booking = bookingService.findById(bookingId);

			if (booking == null) {
				log.info("No booking found with ID: {}", bookingId);
				return RestResponse.build().withError("No booking found with the provided ID.");
			}

			return RestResponse.build().withSuccess("Booking fetched successfully.").withData(booking);

		} catch (Exception e) {
			log.error("Error fetching booking by ID: {}", e.getMessage(), e);
			return RestResponse.build().withError("An error occurred while fetching the booking.");
		}
	}
}