package com.virtustrike.gaming.pvt.software.model.request;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AdminCashBookingRequest {
	private String fullName;
	private String mobileNumber;
	private String email;
	private String gameName;
	private BigDecimal price;
	private String slotTiming;
	private String paymentMode;
	private int players;
}