package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.virtustrike.gaming.pvt.software.entity.ContactUs.Status;

import lombok.Data;

@Data
public class ContactUsResponseModel {
	private int id;
	private String name;
	private String mobileNumber;
	private String email;
	private String description;
	private String subject;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")	private LocalDate submitted_on;
	private Status status;
	private String remark;
}	