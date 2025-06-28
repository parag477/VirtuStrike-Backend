package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.ResetPasswordRequest;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.request.VerifyOtpRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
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
	public ResponseEntity<Object> requestOtp(@RequestBody UserLoginModelRequest loginRequest) {
		try {
			int userId = loginService.sendOtpForLogin(loginRequest);

			return ResponseEntity.ok(RestResponce.build().data(Map.of("userId", userId)).success(200)
					.message("OTP sent to registered mobile number").getResponse());
		} catch (Exception e) {
			log.error("Error during OTP request: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(RestResponce.build().error(401).message("Login failed: " + e.getMessage()).getResponse());
		}
	}

	// VERIFY OTP
	// VERIFY OTP
	@Operation(summary = "Verify OTP", description = "Verifies the OTP entered by the user for login")
		@PostMapping("/sign-in/verify-otp")
		public ResponseEntity<Object> verifyOtp(@RequestBody VerifyOtpRequest request) {
		    try {
		    	UserLoginModelResponse user = loginService.verifyLoginOtp(request.getOtp()); // ✅ only OTP, not mobile

		        return ResponseEntity.ok(RestResponce.build()
		                .data(user)
		                .success(200)
		                .message("Login successful")
		                .getResponse());

		    } catch (Exception e) {
				log.error("Error during OTP varify: {}", e.getMessage(), e);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(RestResponce.build().error(401).message("Otp varification faild : " + e.getMessage()).getResponse());
			}
		}
	
	@Operation(summary = "Request OTP for Password Reset", description = "Sends OTP to registered mobile for password reset")
    @PostMapping("/forgot-password/request-otp")
    public ResponseEntity<Object> requestOtpForPasswordReset(@RequestBody ResetPasswordRequest request) {
        try {
            loginService.sendOtpToResetPassword(request.getMobileNumber(), request.getNewPassword());

            return ResponseEntity.ok(RestResponce.build()
                    .success(200)
                    .message("OTP sent to registered mobile number")
                    .getResponse());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(RestResponce.build()
                            .error(400)
                            .message("Failed to send OTP: " + e.getMessage())
                            .getResponse());
        }
    }

    @Operation(summary = "Verify OTP and Reset Password", description = "Verifies OTP and resets the password")
    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<Object> verifyOtpAndResetPassword(@RequestParam String otp) {
        try {
            loginService.verifyOtpAndUpdatePasswordOnlyWithOtp(otp);

            return ResponseEntity.ok(RestResponce.build()
                    .success(200)
                    .message("Password reset successful")
                    .getResponse());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(RestResponce.build()
                            .error(400)
                            .message("OTP verification failed: " + e.getMessage())
                            .getResponse());
        }
    }
}