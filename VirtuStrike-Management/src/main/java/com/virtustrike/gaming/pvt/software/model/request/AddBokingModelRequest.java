package com.virtustrike.gaming.pvt.software.model.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import lombok.Data;

@Data
public class AddBokingModelRequest {

	private Integer userId;
	private Integer gameId;
	private Integer centerId;
	private Integer slot;
	private LocalDate slotDate;

	private Integer player;
	
	
	
}
