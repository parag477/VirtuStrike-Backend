package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDate;

import com.virtustrike.gaming.pvt.software.entity.ContactUs.Status;

import lombok.Data;

@Data
public class ContactUsResponseModel {
	private String name;
	private String mobileNumber;
	private String email;
	private String description;
	private String subject;
	// @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
	private LocalDate submitted_on;
	private Status status;
	private String remark;
}