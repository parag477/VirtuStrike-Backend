package com.virtustrike.gaming.pvt.software.model.request;



import lombok.Data;

@Data
public class ResetPasswordRequest {
	  private String mobileNumber;
	    private String newPassword;
}
