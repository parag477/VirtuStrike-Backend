package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.request.VerifyOtpRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.service.LoginService;

import jakarta.servlet.http.HttpSession;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Map;

@RestController
@RequestMapping("/user-otp")
@Slf4j
@Tag(name = "OTP Login", description = "Endpoints for requesting and verifying OTP for user login")
public class OtpLoginController {

	@Autowired
	private LoginService loginService;

	// REQUEST OTP
	@Operation(summary = "Request OTP", description = "Sends an OTP to the user's registered mobile number")
	@PostMapping("/sign-in/request-otp")
	public ResponseEntity<Object> requestOtp(@RequestBody UserLoginModelRequest loginRequest, HttpSession session) {
		try {
			int userId = loginService.sendOtpForLogin(loginRequest);

			// Store mobile number in session for later verification
			session.setAttribute("LOGIN_MOBILE", loginRequest.getMobileNumber());

			return ResponseEntity.ok(RestResponce.build().data(Map.of("userId", userId)).success(200)
					.message("OTP sent to registered mobile number").getResponse());
		} catch (Exception e) {
			log.error("Error during OTP request: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(RestResponce.build().error(401).message("Login failed: " + e.getMessage()).getResponse());
		}
	}

	// VERIFY OTP
	@Operation(summary = "Verify OTP", description = "Verifies the OTP entered by the user for login")
	@PostMapping("/sign-in/verify-otp")
	public ResponseEntity<Object> verifyOtp(@RequestBody VerifyOtpRequest request, HttpSession session) {
		try {
			// Get mobile number from session
			String mobileNumber = (String) session.getAttribute("LOGIN_MOBILE");
			if (mobileNumber == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired. Please login again.");
			}

			UserModelResponse user = loginService.verifyLoginOtp(mobileNumber, request.getOtp());

			return ResponseEntity
					.ok(RestResponce.build().data(user).success(200).message("Login successful").getResponse());
		} catch (Exception e) {
			log.error("OTP verification failed: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(RestResponce.build().error(401)
					.message("OTP verification failed: " + e.getMessage()).getResponse());
		}
	}
}