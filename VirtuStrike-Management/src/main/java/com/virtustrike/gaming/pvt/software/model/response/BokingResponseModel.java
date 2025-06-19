package com.virtustrike.gaming.pvt.software.model.response;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BokingResponseModel {

	 private Integer user_id;
	    private Integer game_id;
	   	private String fullName;
    private String email;
    private String mobileNumber;
    private LocalDateTime dateTime;
    private Double price;
    private Integer players;
    private String paymentStatus;
    private String branchLocation;
    
    
    
}
