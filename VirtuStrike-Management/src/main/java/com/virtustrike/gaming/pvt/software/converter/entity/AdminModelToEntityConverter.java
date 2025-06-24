package com.virtustrike.gaming.pvt.software.converter.entity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.Admin;
import com.virtustrike.gaming.pvt.software.model.request.AdminUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.repo.AdminRepo;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AdminModelToEntityConverter {

    @Autowired
    private AdminRepo adminRepo;

    public Admin updateProfile(AdminUpdateRequestModel updateRequest, Admin adminUpdate) {
        if (updateRequest.getFullName() != null && !updateRequest.getFullName().isBlank()) {
            adminUpdate.setFullName(updateRequest.getFullName());
        }

        if (updateRequest.getMobileNumber() != null && !updateRequest.getMobileNumber().isBlank()) {
            adminUpdate.setMobileNumber(updateRequest.getMobileNumber());
        }

        if (updateRequest.getEmail() != null && !updateRequest.getEmail().isBlank()) {
            adminUpdate.setEmail(updateRequest.getEmail());
        }

        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isBlank()) {
            adminUpdate.setPassword(updateRequest.getPassword());
        }

        log.info("Saving updated admin profile for admin ID: {}", adminUpdate.getId());
        
        return adminRepo.save(adminUpdate);
    }
}