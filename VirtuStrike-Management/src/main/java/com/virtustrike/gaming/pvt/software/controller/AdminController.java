package com.virtustrike.gaming.pvt.software.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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

	// @PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Admin login", description = "Logs in an admin using mobile number and password")
	@PostMapping(value = "/sign-in", consumes = "application/json", produces = "application/json")
	public RestResponse signIn(@RequestBody AdminLoginRequestModel adminLoginRequestModel) {
		logger.info("Admin login attempt: {}", adminLoginRequestModel.getMobileNumber());
		try {
			AdminLoginResponseModel admin = adminService.login(adminLoginRequestModel);
			return RestResponse.success().withSuccess("Login successfully", admin);
		} catch (Exception e) {
			logger.error("Admin login failed: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Update admin profile", description = "Updates the admin profile using the provided ID and request data")
	@PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
	public RestResponse updateAdminProfile(@PathVariable("id") int id,
			@RequestBody AdminUpdateRequestModel updateRequest) {
		updateRequest.setId(id);
		logger.info("Admin update requested for ID: {}", id);
		try {
			AdminUpdateResponseModel updatedAdmin = adminService.update(updateRequest);
			return RestResponse.success().withSuccess("Admin profile updated successfully", updatedAdmin);
		} catch (Exception e) {
			logger.error("Admin update failed for ID {}: {}", id, e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}
}