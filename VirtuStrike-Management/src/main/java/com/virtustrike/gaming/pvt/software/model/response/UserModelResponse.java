package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class UserModelResponse {
	private String fullName;
	private String email;
	private String mobileNumber;
	private LocalDate dateOfBirth;
	private String gender;
	private int id;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime createdAt;
	private String role;
}