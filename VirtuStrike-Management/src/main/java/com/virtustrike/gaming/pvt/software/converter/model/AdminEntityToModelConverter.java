package com.virtustrike.gaming.pvt.software.converter.model;

import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.Admin;
import com.virtustrike.gaming.pvt.software.model.response.AdminLoginResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminUpdateResponseModel;

@Component
public class AdminEntityToModelConverter {

	// Login Response
	public static AdminLoginResponseModel LoginResponse(Admin admin) {
		AdminLoginResponseModel adminLoginResponse = new AdminLoginResponseModel();
		adminLoginResponse.setEmail(admin.getEmail());
		adminLoginResponse.setPassword(admin.getPassword());
		adminLoginResponse.setFullName(admin.getFullName());
		adminLoginResponse.setMobileNumber(admin.getMobileNumber());
		return adminLoginResponse;
	}

	// Update Response
	public static AdminUpdateResponseModel updateResponse(Admin admin) {
		AdminUpdateResponseModel adminupdateResponse = new AdminUpdateResponseModel();
		adminupdateResponse.setId(admin.getId());
		adminupdateResponse.setEmail(admin.getEmail());
		adminupdateResponse.setFullName(admin.getFullName());
		adminupdateResponse.setMobileNumber(admin.getMobileNumber());
		adminupdateResponse.setPassword(admin.getPassword());
		return adminupdateResponse;
	}
}