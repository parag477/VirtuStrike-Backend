package com.virtustrike.gaming.pvt.software.model.request;

import lombok.Data;

@Data
public class AdminUpdateRequestModel {
	private int id;
	private String fullName;
	
	private String mobileNumber;
	private String email;
	private String password;	
}