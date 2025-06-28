package com.virtustrike.gaming.pvt.software.service;

import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;

public interface LoginService {
	int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception;
	 UserLoginModelResponse verifyLoginOtp(String otp) throws Exception;
	 
	 void sendOtpToResetPassword(String mobileNumber, String newPassword) throws Exception;
		
	 void verifyOtpAndUpdatePasswordOnlyWithOtp(String otp) throws Exception ;
} 