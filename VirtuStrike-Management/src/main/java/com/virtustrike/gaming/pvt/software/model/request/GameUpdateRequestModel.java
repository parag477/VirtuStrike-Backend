package com.virtustrike.gaming.pvt.software.model.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GameUpdateRequestModel {
	private int id; 
	private String name;
	private String description;
	private BigDecimal pricePerHour;
	private Integer maxPlayers;
	private Integer minPlayers;
	private Integer centerId; 
	private String status;  
	private String imageUrl; 
	private String videoUrl;
	private String story;
}