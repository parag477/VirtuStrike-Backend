package com.virtustrike.gaming.pvt.software.service;

import com.twilio.Twilio;
import com.twilio.rest.verify.v2.service.Verification;
import com.twilio.rest.verify.v2.service.VerificationCheck;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

	@Value("${twilio.account.sid}")
	private String accountSid;

	@Value("${twilio.auth.token}")
	private String authToken;

	@Value("${twilio.verify.service.sid}")
	private String verifyServiceSid;

	// Sends OTP to the given phone number using Twilio Verify API
	public void sendOtp(String phoneNumber) {
		Twilio.init(accountSid, authToken);

		if (!phoneNumber.startsWith("+")) {
			phoneNumber = "+91" + phoneNumber;
		}
		Verification verification = Verification.creator(verifyServiceSid, phoneNumber, "sms").create();
		System.out.println("OTP sent. Status: " + verification.getStatus());
	}

	// Verifies the OTP entered by the user
	public boolean verifyOtp(String phoneNumber, String otp) {
		Twilio.init(accountSid, authToken);

		if (!phoneNumber.startsWith("+")) {
			phoneNumber = "+91" + phoneNumber;
		}
		VerificationCheck verificationCheck = VerificationCheck.creator(verifyServiceSid).setTo(phoneNumber)
				.setCode(otp).create();

		System.out.println("OTP verification status: " + verificationCheck.getStatus());
		return "approved".equalsIgnoreCase(verificationCheck.getStatus());
	}
}