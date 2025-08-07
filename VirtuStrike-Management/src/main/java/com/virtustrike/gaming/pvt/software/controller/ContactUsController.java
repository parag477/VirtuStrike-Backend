package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.*;
import com.virtustrike.gaming.pvt.software.model.response.ContactUsResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.service.ContactUsService;
import com.virtustrike.gaming.pvt.software.entity.ContactUs.Status;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/contactUs")
public class ContactUsController {

	@Autowired
	public ContactUsService contactUsService;

	// Add Contact
	@Operation(summary = "Create a new contact submission", description = "Saves contact details like name, email, subject, and message submitted by the user through the contact form.")
	@PostMapping(value = "/AddContact", consumes = "application/json", produces = "application/json")
	public ResponseEntity<Map<String, Object>> AddContact(@RequestBody ContactUsModelRequest contactUsModelRequest) {
		log.info("Saving user data with Email: {}", contactUsModelRequest.getEmail());

		try {
			contactUsService.AddcontactUs(contactUsModelRequest);
			return ResponseEntity.ok(RestResponce.build().data(contactUsModelRequest).success(200)
					.message("Contact Created Successfully").getResponse());
		} catch (Exception e) {
			log.error("Error during contact creation: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
					.message("Contact creation failed: " + e.getMessage()).getResponse());
		}
	}

	// Find All Contact
	@Operation(summary = "Retrieve all submitted contact forms", description = "Fetches a paginated list of all contact form submissions using provided page number and size.")
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/findAllContact", produces = "application/json")
	public RestResponse findAllContact(@RequestParam("page") Integer page, @RequestParam("size") Integer size) {

		log.info("Fetching all contacts, page: {}, size: {}", page, size);

		try {
			List<ContactUsResponseModel> contactUsModelResponse = contactUsService.findAllContact(page, size);
			long totalCount = contactUsService.countAllContact();

			if (contactUsModelResponse.isEmpty()) {
				return RestResponse.build().withError("No contact records found.").withPageNumber(page)
						.withPageSize(size).withTotalRecords(totalCount).withData(contactUsModelResponse);
			}

			return RestResponse.build().withSuccess("Fetched contact list successfully.").withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalCount).withData(contactUsModelResponse);

		} catch (Exception e) {
			log.error("Error fetching contact list: {}", e.getMessage(), e);
			return RestResponse.build().withError("Fetching contact list failed: " + e.getMessage());
		}
	}

	// Update Status And Remark {ID}
	@Operation(summary = "Update contact status and remark", description = "Updates both status (PENDING, RESOLVED, CLOSED) and remark of a contact submission by ID.")
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping(value = "/updateStatusAndRemark/{id}", produces = "application/json")
	public ResponseEntity<Map<String, Object>> updateStatusAndRemark(@PathVariable("id") int id,
			@RequestParam("status") Status status, @RequestParam(value = "remark", required = false) String remark) {

		log.info("Updating contact ID: {}, New Status: {}, Remark: {}", id, status, remark);
		try {
			contactUsService.updateStatusAndRemark(id, status, remark);
			return ResponseEntity.ok(RestResponce.build().success(200)
					.message("Contact status and remark updated successfully").getResponse());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest()
					.body(RestResponce.build().error(400).message(e.getMessage()).getResponse());
		} catch (Exception e) {
			log.error("Error updating contact status and remark: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
					.message("Failed to update contact status and remark: " + e.getMessage()).getResponse());
		}
	}
}