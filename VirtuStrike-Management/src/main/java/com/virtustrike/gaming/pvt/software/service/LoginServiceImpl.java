package com.virtustrike.gaming.pvt.software.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.UserRole;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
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

	@Override
	public int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception {
		User user = userRepo.findByLogin(loginRequest.getMobileNumber(), loginRequest.getPassword());

		if (user == null || user.getIsDeleted() == 1) {
			throw new Exception("Invalid username or password");
		}

		String fullPhone = "+91" + user.getMobileNumber();
		smsService.sendOtp(fullPhone);
		return user.getId();
	}

	@Override
	public UserModelResponse verifyLoginOtp(String mobileNumber, String otp) throws Exception {
		User user = userRepo.findByMobileNumberUser(mobileNumber);
		if (user == null || user.getIsDeleted() == 1) {
			throw new Exception("User not found");
		}
		String phone = "+91" + mobileNumber;
		boolean isValid = smsService.verifyOtp(phone, otp);

		if (!isValid) {
			throw new Exception("Invalid or expired OTP");
		}

		UserModelResponse response = new UserModelResponse();
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());
		response.setMobileNumber(user.getMobileNumber());
		response.setDateOfBirth(user.getDateOfBirth());

		Optional<UserRole> optionalUserRole = userRoleRepo.findById(user.getId());
		if (optionalUserRole.isPresent() && optionalUserRole.get().getRole() != null) {
			response.setRole(optionalUserRole.get().getRole().getName());
		} else {
			response.setRole("USER");
		}
		return response;
	}
}