package com.virtustrike.gaming.pvt.software.model.response;

import java.math.BigDecimal;
import java.sql.Timestamp;

import lombok.Data;

@Data
public class AdminCashBookingResponseModel {
	private int id;
	private String fullName;
	private String mobileNumber;
	private String email;
	private String gameName;
	private BigDecimal price;
	private String paymentMode;
	private int players;
	private String slotTiming;
	private Timestamp createdAt;
}