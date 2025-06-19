package com.virtustrike.gaming.pvt.software.model.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import lombok.Data;

@Data
public class UserSignupModelRequest {

	
	
	private String fullName;
	private String gender;

	private String email;
	private String mobileNumber;
	private String password;

	private LocalDate dateOfBirth;
	
	private Integer roleId;

}
