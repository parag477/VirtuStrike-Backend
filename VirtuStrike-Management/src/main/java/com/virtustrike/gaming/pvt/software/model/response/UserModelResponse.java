package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserModelResponse {
	private String fullName;
	private String email;
	private String mobileNumber;
	private LocalDate dateOfBirth;
	private String gender;
	private int id;
	private LocalDateTime createdAt;
	private String role;
	
}