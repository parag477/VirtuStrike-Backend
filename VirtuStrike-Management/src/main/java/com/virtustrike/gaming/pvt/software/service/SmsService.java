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

	public void sendOtp(String phoneNumber) {
		Twilio.init(accountSid, authToken);
		Verification verification = Verification.creator(verifyServiceSid, phoneNumber, "sms").create();

		System.out.println("OTP sent. Status: " + verification.getStatus());
	}

	public boolean verifyOtp(String phoneNumber, String otp) {
		Twilio.init(accountSid, authToken);
		VerificationCheck verificationCheck = VerificationCheck.creator(verifyServiceSid).setTo(phoneNumber)
				.setCode(otp).create();

		return "approved".equals(verificationCheck.getStatus());
	}
}

//package com.virtustrike.gaming.pvt.software.service;
//
//import com.twilio.Twilio;
//import com.twilio.rest.api.v2010.account.Message;
//import com.twilio.type.PhoneNumber;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//public class SmsService {
//
//    @Value("${twilio.account.sid}")
//    private String accountSid;
//
//    @Value("${twilio.auth.token}")
//    private String authToken;
//
//    @Value("${twilio.sms.from}")
//    private String smsFrom;
//
//    public void sendOtp(String phoneNumber, int otp) {
//        Twilio.init(accountSid, authToken);
//
//        String smsContent = "Your OTP for VirtuStrike is: " + otp;
//
//        Message message = Message.creator(
//                new PhoneNumber(phoneNumber),   // to number (with +91)
//                new PhoneNumber(smsFrom),       // your Twilio phone number
//                smsContent
//        ).create();
//
//        System.out.println("SMS OTP sent. SID: " + message.getSid());
//    }
//}

//package com.virtustrike.gaming.pvt.software.service;
//
//import com.twilio.Twilio;
//import com.twilio.rest.verify.v2.service.Verification;
//import com.twilio.rest.verify.v2.service.VerificationCheck;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//public class SmsService {
//
//    @Value("${twilio.account.sid}")
//    private String accountSid;
//
//    @Value("${twilio.auth.token}")
//    private String authToken;
//
//    @Value("${twilio.verify.service.sid}")
//    private String verifyServiceSid;
//
//    public void sendOtp(String phoneNumber, String otp)
// {
//        Twilio.init(accountSid, authToken);
//        Verification verification = Verification.creator(
//                verifyServiceSid,
//                phoneNumber,
//                "sms"
//        ).create();
//
//        System.out.println("OTP sent. Status: " + verification.getStatus());
//    }
//
//    public boolean verifyOtp(String phoneNumber, String otp) {
//        Twilio.init(accountSid, authToken);
//        VerificationCheck verificationCheck = VerificationCheck.creator(verifyServiceSid)
//                .setTo(phoneNumber)
//                .setCode(otp)
//                .create();
//
//        return "approved".equals(verificationCheck.getStatus());
//    }
//}