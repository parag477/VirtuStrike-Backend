package com.virtustrike.gaming.pvt.software.converter.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;

@Component
public class UserEntityToModelConverter {

	public List<UserModelResponse> findAllUsers(List<User> userList) {
		List<UserModelResponse> userResponseList = new ArrayList<>();

		for (User user : userList) {
			UserModelResponse response = new UserModelResponse();
			response.setId(user.getId());
			response.setFullName(user.getFullName());
			response.setEmail(user.getEmail());
			response.setMobileNumber(user.getMobileNumber());
			response.setGender(user.getGender());
			// response.setDateOfBirth(user.getDateOfBirth());
			// response.setCreatedAt(user.getCreatedAt());
			// Optionally add status if available in User entity
			// response.setStatus(user.getStatus());
			userResponseList.add(response);
		}
		return userResponseList;
	}
}