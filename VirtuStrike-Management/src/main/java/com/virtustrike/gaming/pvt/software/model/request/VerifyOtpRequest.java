package com.virtustrike.gaming.pvt.software.model.request;

import lombok.Data;

@Data
public class VerifyOtpRequest {
	private String mobileNumber;
	private String otp;
}