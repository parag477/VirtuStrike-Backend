package com.virtustrike.gaming.pvt.software.model.request;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class GameAddRequestModel {

	private String name;
	private String description;
    private BigDecimal pricePerHour;
	private int maxPlayers;
	private int centerId; 
    private List<String> imageUrl;
}
