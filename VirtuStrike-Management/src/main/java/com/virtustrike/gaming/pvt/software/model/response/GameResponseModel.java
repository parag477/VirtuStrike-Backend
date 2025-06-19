package com.virtustrike.gaming.pvt.software.model.response;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.virtustrike.gaming.pvt.software.entity.Game;

import lombok.Data;

@Data
public class GameResponseModel {

	private int id;
	private Integer centerId; // Nullable
	private String centerName;
	private String name;
	private String description;

	private BigDecimal pricePerHour;
	private int maxPlayers;

	private Game.GameStatus status; // Enum for status
	private Date createdAt;
	private String imageUrl;

}
