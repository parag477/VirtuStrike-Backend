package com.virtustrike.gaming.pvt.software.model.request;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class AddBookingModelRequest {
	private Integer userId;
	private Integer gameId;
	private Integer centerId;
	private List<Integer> slots;
	private LocalDate slotDate;
	private Integer player;
	private Double totalPrice;
}