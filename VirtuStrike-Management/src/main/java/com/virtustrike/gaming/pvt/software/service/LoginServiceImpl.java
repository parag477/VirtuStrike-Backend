package com.virtustrike.gaming.pvt.software.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.UserRole;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRoleRepo;

@Service
public class LoginServiceImpl implements LoginService {

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private UserRoleRepo userRoleRepo;

	@Autowired
	private SmsService smsService;

	private String currentMobile;

	private String newPasswordForReset;

	// Send OTP For Login
	@Override
	public int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception {
		User user = userRepo.findByLogin(loginRequest.getMobileNumber(), loginRequest.getPassword());
		if (user == null || user.getIsDeleted() == 1) {
			throw new Exception("Invalid mobile number or password");
		}
		this.currentMobile = user.getMobileNumber();
		smsService.sendOtp(this.currentMobile);
		return user.getId();
	}

	// Verify Login OTP
	@Override
	public UserLoginModelResponse verifyLoginOtp(String otp) throws Exception {
		if (currentMobile == null)
			throw new Exception("Login session expired");

		boolean isValid = smsService.verifyOtp(currentMobile, otp);
		if (!isValid)
			throw new Exception("Invalid OTP");

		User user = userRepo.findByMobileNumberAndIsDeleted(currentMobile, 0);
		if (user == null)
			throw new Exception("User not found");

		Optional<UserRole> userRole = userRoleRepo.findByUserIdAndIsDeleted(user.getId(), 0);
		String role = userRole.map(r -> r.getRole().getName()).orElse("USER");

		UserLoginModelResponse response = new UserLoginModelResponse();
		response.setUserId(user.getId());
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());
		response.setMobileNumber(user.getMobileNumber());
		response.setRole(role);
		return response;
	}

	// Send OTP To Reset Password
	@Override
	public void sendOtpToResetPassword(String mobileNumber, String newPassword) throws Exception {
		User user = userRepo.findByMobileNumberAndIsDeleted(mobileNumber, 0);
		if (user == null)
			throw new Exception("Mobile number not registered");
		smsService.sendOtp(mobileNumber);
		this.currentMobile = mobileNumber;
		this.newPasswordForReset = newPassword;
	}

	// Verify OTP And Update Password Only With OTP
	@Override
	public void verifyOtpAndUpdatePasswordOnlyWithOtp(String otp) throws Exception {
		if (currentMobile == null || newPasswordForReset == null) {
			throw new Exception("Session expired");
		}

		boolean isValid = smsService.verifyOtp(currentMobile, otp);
		if (!isValid)
			throw new Exception("Invalid OTP");

		User user = userRepo.findByMobileNumberAndIsDeleted(currentMobile, 0);
		if (user == null)
			throw new Exception("User not found");

		user.setPassword(newPasswordForReset);
		userRepo.save(user);
	}
}