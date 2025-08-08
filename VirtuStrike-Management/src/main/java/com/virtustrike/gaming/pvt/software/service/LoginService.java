package com.virtustrike.gaming.pvt.software.service;

import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;

public interface LoginService {
   
	int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception;

    UserLoginModelResponse verifyLoginOtp(String otp) throws Exception;

    void sendOtpToResetPassword(String mobileNumber, String newPassword) throws Exception;

    void verifyOtpAndResetPassword(String mobileNumber, String otp, String newPassword) throws Exception;
}