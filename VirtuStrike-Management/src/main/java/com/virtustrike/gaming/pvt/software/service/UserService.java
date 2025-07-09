package com.virtustrike.gaming.pvt.software.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.Role;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.UserRole;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.request.UserSignupModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.repo.RoleRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRoleRepo;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private UserRoleRepo userRoleRepo;

	@Autowired
	private RoleRepo roleRepo;

	// User registration with role assignment (default: User role)
	@Transactional
	public void signup(UserSignupModelRequest request) throws Exception {
		// Create new user
		User user = new User();
		user.setFullName(request.getFullName());
		user.setEmail(request.getEmail());
		user.setPassword(request.getPassword());
		user.setMobileNumber(request.getMobileNumber());
		user.setGender(request.getGender());
		user.setDateOfBirth(request.getDateOfBirth());
		user.setIsDeleted((byte) 0);

		// Save user to get generated ID
		User savedUser = userRepo.save(user);

		// Fetch role (default to roleId = 1 if null)
		int roleId = (request.getRoleId() != null) ? request.getRoleId() : 1;
		Role role = roleRepo.findById(roleId)
				.orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId));

		// Assign role to user
		UserRole userRole = new UserRole();
		userRole.setUser(savedUser);
		userRole.setRole(role);
		userRole.setIsDeleted((byte) 0);

		// Save UserRole mapping
		userRoleRepo.save(userRole);
	}

	// Fetch paginated list of users with response mapping
	public List<UserModelResponse> findAllUser(Integer page, Integer size) throws Exception {

		// Fetch users with pagination
		org.springframework.data.domain.Page<User> userPage = userRepo.findAll(PageRequest.of(page, size));
		List<User> userList = userPage.getContent();

		// Prepare list of response DTOs
		List<UserModelResponse> userResponseModel = new ArrayList<>();
		for (User user : userList) {
			UserModelResponse responseModel = new UserModelResponse();
			responseModel.setId(user.getId());
			responseModel.setFullName(user.getFullName());
			responseModel.setEmail(user.getEmail());
			responseModel.setMobileNumber(user.getMobileNumber());
			responseModel.setDateOfBirth(user.getDateOfBirth());
			responseModel.setGender(user.getGender());
			responseModel.setCreatedAt(user.getCreatedAt());
			userResponseModel.add(responseModel);
		}
		return userResponseModel;
	}

	// Soft delete (or restore) user by ID
	public void softDeleteById(Integer id, boolean isActive) throws Exception {
		Optional<User> userOptional = userRepo.findById(id);
		if (!userOptional.isPresent()) {
			throw new Exception("User does not exist with ID: " + id);
		}

		User user = userOptional.get();
		user.setIsDeleted((byte) (isActive ? 0 : 1));
		userRepo.save(user);
	}

	// User login using mobile number and password
	public UserModelResponse login(UserLoginModelRequest userRequestModel) throws Exception {
		String userName = userRequestModel.getMobileNumber();
		String password = userRequestModel.getPassword();

		try {
			User user = userRepo.findByLogin(userName, password);
			if (user != null && user.getIsDeleted() != 1) {

				// Create login response
				UserModelResponse responseModel = new UserModelResponse();
				responseModel.setFullName(user.getFullName());
				responseModel.setEmail(user.getEmail());
				responseModel.setMobileNumber(user.getMobileNumber());
				responseModel.setDateOfBirth(user.getDateOfBirth());
				return responseModel;
			}
		} catch (Exception e) {
			log.error("Login failed for mobile: {}, reason: {}", userName, e.getMessage(), e);
		}
		return null;
	}

	// Count total number of non-deleted users
	public long countAllUser() {
		return userRepo.countAllUsers();
	}
}