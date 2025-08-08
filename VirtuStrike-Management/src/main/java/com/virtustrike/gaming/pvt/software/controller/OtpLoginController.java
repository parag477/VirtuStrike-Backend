package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.ResetPasswordRequest;
import com.virtustrike.gaming.pvt.software.model.request.UserForgotPasswordModelRequest;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.request.VerifyOtpRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.security.TokenProvider;
import com.virtustrike.gaming.pvt.software.service.LoginService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/otp")
@Slf4j
@Tag(name = "OTP Login", description = "Endpoints for requesting and verifying OTP for user login")
public class OtpLoginController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private TokenProvider tokenProvider;

    @PostMapping("/sign-in/request")
    public ResponseEntity<Object> requestOtp(@RequestBody UserLoginModelRequest loginRequest) {
        try {
            int userId = loginService.sendOtpForLogin(loginRequest);
            return ResponseEntity.ok(
                RestResponce.build()
                    .data(Map.of("userId", userId))
                    .success(200)
                    .message("OTP sent successfully to your registered mobile number.")
                    .getResponse()
            );
        } catch (Exception e) {
            log.error("Error during OTP request: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(RestResponce.build()
                    .error(401)
                    .message("Login failed: " + e.getMessage())
                    .getResponse());
        }
    }

    @PostMapping("/sign-in/verify")
    public ResponseEntity<Object> verifyOtp(@RequestBody VerifyOtpRequest request, HttpServletResponse response) {
        try {
            UserLoginModelResponse user = loginService.verifyLoginOtp(request.getOtp());

            String token = tokenProvider.generateTokenReturnString(
                user.getFullName(), "", user.getEmail(), user.getUserId(),
                user.getMobileNumber(), List.of(user.getRole())
            );

            response.addHeader("Authorization", "Bearer " + token);

            return ResponseEntity.ok(
                RestResponce.build()
                    .data(Map.of("token", token, "user", user))
                    .success(200)
                    .message("OTP verified successfully. Login successful.")
                    .getResponse()
            );

        } catch (Exception e) {
            log.error("OTP verification error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(RestResponce.build()
                    .error(401)
                    .message("OTP verification failed: " + e.getMessage())
                    .getResponse());
        }
    }

    @PostMapping("/forgot-password/request")
    public ResponseEntity<Object> requestOtpForPasswordReset(@RequestBody ResetPasswordRequest request) {
        try {
            loginService.sendOtpToResetPassword(request.getMobileNumber(), request.getNewPassword());
            return ResponseEntity.ok(
                RestResponce.build()
                    .success(200)
                    .message("OTP for password reset sent successfully.")
                    .getResponse()
            );
        } catch (Exception e) {
            log.error("Failed to send reset OTP: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(RestResponce.build()
                    .error(400)
                    .message("Failed to send OTP: " + e.getMessage())
                    .getResponse());
        }
    }

    @PostMapping("/forgot-password/verify")
    public ResponseEntity<Object> verifyOtpAndResetPassword(@RequestBody @Valid UserForgotPasswordModelRequest request) {
        try {
            loginService.verifyOtpAndResetPassword(
                request.getMobileNumber(),
                request.getOtp(),
                request.getPassword()
            );

            return ResponseEntity.ok(
                RestResponce.build()
                    .success(200)
                    .message("✅ OTP verified. Password reset successfully.")
                    .getResponse()
            );
        } catch (Exception e) {
            log.error("❌ OTP verification for reset failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(RestResponce.build()
                    .error(400)
                    .message("⚠️ Password reset failed: " + e.getMessage())
                    .getResponse());
        }
    }
}