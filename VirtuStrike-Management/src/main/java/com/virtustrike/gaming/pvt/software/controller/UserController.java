package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.*;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.service.UserService;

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
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService userService;

	// NEW USER REGISTRATION
	@Operation(summary = "Register a new user", description = "Registers a new user by saving the provided user details")
	@PostMapping(value = "/sign-up", consumes = "application/json", produces = "application/json")
	public ResponseEntity<Map<String, Object>> signup(@RequestBody UserSignupModelRequest userModelRequest) {
		log.info("User Signup: Attempting to register user with email: {}", userModelRequest.getEmail());

		try {
			userService.signup(userModelRequest);
			log.info("User Signup: Successfully registered.");
			return ResponseEntity.ok(RestResponce.build().data(userModelRequest).success(200)
					.message("User registered successfully.").getResponse());
		} catch (Exception e) {
			log.error("User Signup: Failed due to: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
					.message("User signup failed. Reason: " + e.getMessage()).getResponse());
		}
	}

	// USER SIGN IN
//	@Operation(summary = "User Sign-In", description = "Validates user credentials and returns user details upon successful authentication")
//	@PostMapping(value = "/sign-in", consumes = "application/json", produces = "application/json")
//	public ResponseEntity<Object> login(@RequestBody UserLoginModelRequest userRequestModel) {
//		log.info("User Sign-In: Attempting sign-in for username: {}", userRequestModel.getUserName());
//
//		try {
//			UserModelResponse response = userService.login(userRequestModel);
//
//			if (response != null) {
//				return ResponseEntity.ok(
//						RestResponce.build().data(response).success(200).message("Sign-In Successful").getResponse());
//			} else {
//				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//						.body(RestResponce.build().error(401).message("Invalid username or password").getResponse());
//			}
//		} catch (Exception e) {
//			log.error("User Sign-In: Error during login: {}", e.getMessage(), e);
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
//					RestResponce.build().error(500).message("Sign-In failed due to an internal error.").getResponse());
//		}
//	}

	// FIND ALL USER
	@Operation(summary = "Fetch paginated list of users", description = "Retrieves all user details in a paginated format using page number and page size")
	@GetMapping(value = "/findAllUser", produces = "application/json")
	public ResponseEntity<Object> findAllUser(@RequestParam("page") Integer page, @RequestParam("size") Integer size) {
		log.info("Fetch Users: page={}, size={}", page, size);
		try {
			List<UserModelResponse> userResponseModel = userService.findAllUser(page, size);
			log.info("Fetch Users: Retrieved {} users.", userResponseModel.size());
			return new ResponseEntity<>(userResponseModel, HttpStatus.OK);
		} catch (Exception e) {
			log.error("Fetch Users: Error occurred - {}", e.getMessage(), e);
			return new ResponseEntity<>("Error fetching users:" + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// FORGOT USER PASSWORD
	@Operation(summary = "Forgot password", description = "Updates the password for a user who has forgotten their credentials")
	@PutMapping(value = "/forgotUserPassword", consumes = "application/json", produces = "application/json")
	public ResponseEntity<Map<String, Object>> forgotUserPassword(@RequestBody UserForgotPasswordModelRequest request) {
		log.info("Password Reset: Attempting password reset for user: {}", request.getUserName());
		try {
			userService.forgotPassword(request.getUserName(), request.getPassword());
			log.info("Password Reset: Password updated successfully.");
			return ResponseEntity
					.ok(RestResponce.build().success(200).message("User password updated successfully.").getResponse());
		} catch (Exception e) {
			log.error("Password Reset: Failed for user {}: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
					.message("Password update failed. Reason: " + e.getMessage()).getResponse());
		}
	}

	// SOFT DELETE
	@Operation(summary = "Soft delete or restore a user by ID", description = "Updates the active status of a user. If status=0, user will be inactive; otherwise, active.")
	@DeleteMapping(value = "/soft-delete", produces = "application/json")
	public ResponseEntity<Map<String, Object>> softDeleteById(@RequestParam("id") Integer id,
			@RequestParam(required = false) Integer status) {
		try {
			boolean isActive = (status == null || status == 0);
			userService.softDeleteById(id, isActive);
			return ResponseEntity.ok(RestResponce.build().data(id).success(200)
					.message("User status updated successfully.").getResponse());
		} catch (Exception e) {
			log.error("Soft Delete: Failed to update status for user ID {}:", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
					RestResponce.build().error(500).message("Failed to update user status. Reason: ").getResponse());
		}
	}
}