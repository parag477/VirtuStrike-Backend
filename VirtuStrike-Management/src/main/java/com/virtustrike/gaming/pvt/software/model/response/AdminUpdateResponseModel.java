package com.virtustrike.gaming.pvt.software.model.response;

import lombok.Data;

@Data
public class AdminUpdateResponseModel {
	private int id;
	private String fullName;
	private String email;
	private String mobileNumber;
	private String password;
}