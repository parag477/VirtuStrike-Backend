package com.virtustrike.gaming.pvt.software.model.response;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.virtustrike.gaming.pvt.software.entity.Game;

import lombok.Data;

@Data
public class GameResponseModel {
	private int id;
	private Integer centerId; 
	private String centerName;
	private String name;
	private String description;
	private BigDecimal pricePerHour;
	private int maxPlayers;
	private int minPlayers;
	private Game.GameStatus status;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
	private Date createdAt;
    @JsonProperty("image_url")
	private String imageUrl;
    @JsonProperty("video_url")
    private String videoUrl;
    private String story;
}