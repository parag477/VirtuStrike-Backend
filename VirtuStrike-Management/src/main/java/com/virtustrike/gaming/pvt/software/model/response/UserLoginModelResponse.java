package com.virtustrike.gaming.pvt.software.model.response;

import lombok.Data;

@Data
public class UserLoginModelResponse {
	
	 private int userId;
	    private String fullName;
	    private String email;
	    
	    private String mobileNumber;
	    
	    private String role ;
	   
}