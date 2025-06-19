package com.virtustrike.gaming.pvt.software.model.request;

import lombok.Data;

@Data
public class UserLoginModelRequest {
	private  String mobileNumber;
	private String  password;
}