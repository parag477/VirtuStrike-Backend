package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.*;
import com.virtustrike.gaming.pvt.software.model.response.ContactUsResponseModel;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.service.ContactUsService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

	// ADD CONTACT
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

	// FIND ALL CONTACT
	@Operation(summary = "Retrieve all submitted contact forms", description = "Fetches a paginated list of all contact form submissions using provided page number and size.")
	@PostMapping(value = "/findAllContact", produces = "application/json")
	public ResponseEntity<Map<String, Object>> findAllContact(@RequestParam("page") Integer page,
			@RequestParam("size") Integer size) {
		log.info("Fetching all contacts, page: {}, size: {}", page, size);
		try {
			List<ContactUsResponseModel> contactUsModelResponse = contactUsService.findAllContact(page, size);
			return ResponseEntity.ok(RestResponce.build().data(contactUsModelResponse).success(200)
					.message("Fetched contact list successfully.").getResponse());
		} catch (Exception e) {
			log.error("Error fetching contact list: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
					.message("Fetching contact list failed: " + e.getMessage()).getResponse());
		}
	}
}