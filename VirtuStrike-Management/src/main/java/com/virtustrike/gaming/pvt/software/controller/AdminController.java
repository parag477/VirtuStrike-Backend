package com.virtustrike.gaming.pvt.software.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.request.AdminLoginRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.AdminUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminLoginResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminUpdateResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.AdminService;

import io.swagger.v3.oas.annotations.Operation;

@Controller
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/admin")
public class AdminController {

	private final Logger logger = LoggerFactory.getLogger(AdminController.class);

	@Autowired
	private AdminService adminService;

	public AdminController() {
		logger.info("AdminController object created!");
	}

	// Admin Login
	@Operation(summary = "Admin login", description = "Logs in an admin using mobile number and password")
	@PostMapping(value = "/sign-in", consumes = "application/json", produces = "application/json")
	public RestResponse signIn(@RequestBody AdminLoginRequestModel adminLoginRequestModle) {
		logger.info("Admin login attempt:{} ", adminLoginRequestModle.getMobileNumber());
		try {
			AdminLoginResponseModel admin = adminService.login(adminLoginRequestModle);

			return RestResponse.success().withSuccess("login successfully", admin);
		} catch (Exception e) {

			logger.error("Admin login failed: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	// Update Admin Profile
	@Operation(summary = "Update admin profile", description = "Updates the admin profile using the provided ID and request data")
	@PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
	public RestResponse admin(@PathVariable("id") int id, @RequestBody AdminUpdateRequestModel updateRequest) {
		logger.info("Admin update requested for ID: {}", id);
		logger.info("Admin update : {} ", updateRequest.getId());

		try {

			updateRequest.setId(id);

			AdminUpdateResponseModel updatedAdmin = adminService.update(updateRequest);
			return RestResponse.success().withSuccess(" Admin profile Update succesfully", updatedAdmin);

		} catch (Exception e) {
			logger.error("Admin update failed for ID {}: {}", id, e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}
}