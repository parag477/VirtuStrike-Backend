package com.virtustrike.gaming.pvt.software.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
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

@Service
public class UserService {

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private UserRoleRepo userRoleRepo;

	@Autowired
	private RoleRepo roleRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Transactional
	public void signup(UserSignupModelRequest request) throws Exception {
		if (userRepo.existsByEmailOrMobileNumber(request.getEmail(), request.getMobileNumber())) {
			throw new Exception("User already exists with the given email or mobile number.");
		}

		User user = new User();
		user.setFullName(request.getFullName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword())); // encrypted
		user.setMobileNumber(request.getMobileNumber());
		user.setGender(request.getGender());
		user.setDateOfBirth(request.getDateOfBirth());
		user.setIsDeleted((byte) 0);

		User savedUser = userRepo.save(user);

		int roleId = request.getRoleId() != null ? request.getRoleId() : 1;
		Role role = roleRepo.findById(roleId)
				.orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId));

		UserRole userRole = new UserRole();
		userRole.setUser(savedUser);
		userRole.setRole(role);
		userRole.setIsDeleted((byte) 0);

		userRoleRepo.save(userRole);
	}

	public List<UserModelResponse> findAllUser(Integer page, Integer size) {
	    Page<User> userPage = userRepo.findUsersByUserRole(PageRequest.of(page, size));
	    List<UserModelResponse> responseList = new ArrayList<>();

	    for (User user : userPage.getContent()) {
	        UserModelResponse response = new UserModelResponse();
	        response.setId(user.getId());
	        response.setFullName(user.getFullName());
	        response.setEmail(user.getEmail());
	        response.setMobileNumber(user.getMobileNumber());
	        response.setDateOfBirth(user.getDateOfBirth());
	        response.setGender(user.getGender());
	        response.setCreatedAt(user.getCreatedAt());
	        responseList.add(response);
	    }
	    return responseList;
	}

	public void softDeleteById(Integer id, boolean isActive) throws Exception {
		Optional<User> userOptional = userRepo.findById(id);
		if (userOptional.isEmpty()) {
			throw new Exception("User not found with ID: " + id);
		}

		User user = userOptional.get();
		user.setIsDeleted((byte) (isActive ? 0 : 1));
		userRepo.save(user);
	}

	public UserModelResponse login(UserLoginModelRequest request) throws Exception {
		Optional<User> userOptional = userRepo.findByMobileNumber(request.getMobileNumber());

		if (userOptional.isEmpty()) {
			throw new Exception("User not found with mobile number: " + request.getMobileNumber());
		}

		User user = userOptional.get();

		if (user.getIsDeleted() == 1) {
			throw new Exception("User account is deactivated.");
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new Exception("Invalid credentials.");
		}

		UserModelResponse response = new UserModelResponse();
		response.setId(user.getId());
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());
		response.setMobileNumber(user.getMobileNumber());
		response.setDateOfBirth(user.getDateOfBirth());
		response.setGender(user.getGender());
		response.setCreatedAt(user.getCreatedAt());

		return response;
	}

	public long countAllUser() {
	    return userRepo.countUsersByUserRole();
	}
}