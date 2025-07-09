package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class BookingResponseModel {
	private Integer user_id;
	private Integer game_id;
	private String fullName;
	private String email;
	private String mobileNumber;
	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")	private LocalDateTime dateTime;
	private Double price;
	private Integer players;
	private String paymentStatus;
	private String branchLocation;
}