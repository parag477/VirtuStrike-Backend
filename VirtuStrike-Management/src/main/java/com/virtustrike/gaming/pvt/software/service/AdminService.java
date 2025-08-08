package com.virtustrike.gaming.pvt.software.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.entity.AdminModelToEntityConverter;
import com.virtustrike.gaming.pvt.software.converter.model.AdminEntityToModelConverter;
import com.virtustrike.gaming.pvt.software.entity.Admin;
import com.virtustrike.gaming.pvt.software.model.request.AdminLoginRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.AdminUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminLoginResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.AdminUpdateResponseModel;
import com.virtustrike.gaming.pvt.software.repo.AdminRepo;

@Service
public class AdminService {

	@Autowired
	private AdminRepo adminRepo;
	@Autowired
	private AdminModelToEntityConverter adminModelToEntityConverter;

	// Admin Login
	public AdminLoginResponseModel login(AdminLoginRequestModel adminLoginRequestModel) throws Exception {
		Admin admin = adminRepo.findbyemail(adminLoginRequestModel.getMobileNumber());
		if (admin == null) {
			throw new Exception("admin  not found with given MobileNumber ");
		}
		if (!admin.getPassword().equals(adminLoginRequestModel.getPassword())) {
			throw new Exception("Incorrect MobileNumber and password.");
		}

		return AdminEntityToModelConverter.LoginResponse(admin);
	}

	// Admin Update
	public AdminUpdateResponseModel update(AdminUpdateRequestModel adminUpdateRequestModel) {
		Admin existingAdmin = adminRepo.findById(adminUpdateRequestModel.getId())
				.orElseThrow(() -> new RuntimeException("Admin not found"));

		Admin updatedAdmin = adminModelToEntityConverter.updateProfile(adminUpdateRequestModel, existingAdmin);
		Admin savedAdmin = adminRepo.save(updatedAdmin);

		AdminUpdateResponseModel response = AdminEntityToModelConverter.updateResponse(savedAdmin);

		return response;
	}
}