package com.virtustrike.gaming.pvt.software.model.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GameUpdateRequestModel {

	private int id; // ID of the game to update
	private String name;
	private String description;
	private BigDecimal pricePerHour;
	private Integer maxPlayers;
	private Integer centerId; // Nullable
	private String status; // Should match the GameStatus enum
	private String imageUrl; // New image URL
}
