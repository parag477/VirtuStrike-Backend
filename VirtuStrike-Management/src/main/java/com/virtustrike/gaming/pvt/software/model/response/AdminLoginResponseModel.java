package com.virtustrike.gaming.pvt.software.model.response;

import lombok.Data;

@Data
public class AdminLoginResponseModel {
	private String email;
	private String password;
	private String fullName;

	private String mobileNumber;	
}