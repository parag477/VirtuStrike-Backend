package com.virtustrike.gaming.pvt.software.service;

import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;

public interface LoginService {
	int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception;

	UserModelResponse verifyLoginOtp( String MobileNumber ,String otp) throws Exception;
}