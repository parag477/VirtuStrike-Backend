package com.virtustrike.gaming.pvt.software.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.request.AdminLoginRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.AdminUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminLoginResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminUpdateResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.AdminService;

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

	// ADMIN LOGIN
	@RequestMapping(method = RequestMethod.POST, value = "/login", consumes = "application/json", produces = "application/json")
	public RestResponse login(@RequestBody AdminLoginRequestModel adminLoginRequestModle) {
		logger.info("Admin login attempt:{} ", adminLoginRequestModle.getMobileNumber());
		try {
			AdminLoginResponseModel admin = adminService.login(adminLoginRequestModle);

			return RestResponse.success().withSuccess("login successfully", admin);
		} catch (Exception e) {
			logger.error(e.getMessage(), e, e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	// UPDATE ADMIN PROFILE
	@PutMapping(value = "/{id}")
	// @RequestMapping(method = RequestMethod.PUT, value = "/update", consumes =
	// "application/json", produces = "application/json")
	public RestResponse admin(@PathVariable("id") int id, @RequestBody AdminUpdateRequestModel updateRequest) {

		logger.info("Admin update requested for ID: {}", id);
		logger.info("Admin update : {} ", updateRequest.getId());

		try {

			updateRequest.setId(id);

			AdminUpdateResponseModel updatedAdmin = adminService.update(updateRequest);
			return RestResponse.success().withSuccess(" Admin profile Update succesfully", updatedAdmin);

		} catch (Exception e) {
			logger.error(e.getMessage(), e, e);
			return RestResponse.build().withError(e.getMessage());
		}
	}
}