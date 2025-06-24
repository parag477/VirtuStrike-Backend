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
	private SmsService smsService;

	@Autowired
	private UserRoleRepo userRoleRepo;

	@Autowired
	private RoleRepo roleRepo;

	@Transactional
	public void signup(UserSignupModelRequest request) throws Exception {
		// ✅ Check for duplicate email
//	    if (userRepo.findByEmailUser(request.getEmail()) != null) {
//	        throw new Exception("Email already exists, please try another.");
//	    }
//
//	    // ✅ Check for duplicate mobile number
//	    if (userRepo.findByMobileNumberUser(request.getMobileNumber()) != null) {
//	        throw new Exception("Mobile number already exists, please try another.");
//	    }

		// ✅ Create and Save User
	    User user = new User();
	    user.setFullName(request.getFullName());
	    user.setEmail(request.getEmail());
	    user.setPassword(request.getPassword()); // You should hash this in production
	    user.setMobileNumber(request.getMobileNumber());
	    user.setGender(request.getGender());
	    user.setDateOfBirth(request.getDateOfBirth());
	    user.setIsDeleted((byte) 0);

	    // Save the user first to get the generated ID
	    User savedUser = userRepo.save(user); // ✅ Now user has ID

	    // ✅ Get Role
	    int roleId = (request.getRoleId() != null) ? request.getRoleId() : 1; // Default to User role
	    Role role = roleRepo.findById(roleId)
	        .orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId));

	    // ✅ Create and Save UserRole
	    UserRole userRole = new UserRole();
	    userRole.setUser(savedUser); // ✅ Saved user with ID
	    userRole.setRole(role);
	    userRole.setIsDeleted((byte) 0);

	    userRoleRepo.save(userRole);
	}
//	public void signup(UserSignupModelRequest userModelRequest) throws Exception {
//	    // Validation steps (already added)
//		
//		User userEmail = userRepo
//				.findByEmailUser(userModelRequest.getEmail());
//		if (userEmail != null) {
//			throw new Exception("Email already exists, please try another.");
//		}
//
//		User userMobileNumber = userRepo.findByMobileNumberUser(userModelRequest.getMobileNumber());
//		if (userMobileNumber != null) {
//			throw new Exception("Mobile number already exists, please try another.");
//		}
//
//	    // Create new user
//	    User user = new User();
//	    user.setFullName(userModelRequest.getFullName());
//	    user.setEmail(userModelRequest.getEmail());
//	    user.setMobileNumber(userModelRequest.getMobileNumber());
//	    user.setPassword(userModelRequest.getPassword());
//	    user.setGender(userModelRequest.getGender());
//	    user.setDateOfBirth(userModelRequest.getDateOfBirth());
//
//	    // Generate OTP
//	    int otp = (int)(Math.random() * 9000) + 1000;
//	    user.setOtp(otp);
//
//	    // Save user
//	    User savedUser = userRepo.save(user);
//	    System.out.println("UserId saved: " + savedUser.getId());
//
//	    // Send SMS
//	    smsService.sendOtp(user.getMobileNumber());
//	}

	public List<UserModelResponse> findAllUser(Integer page, Integer size) throws Exception {

		org.springframework.data.domain.Page<User> userPage = userRepo.findAll(PageRequest.of(page, size)); // Get
																											// Page<User>
		List<User> userList = userPage.getContent(); // Extract List<User>

		List<UserModelResponse> userResponseModel = new ArrayList<>();

		for (User user : userList) {
			com.virtustrike.gaming.pvt.software.model.response.UserModelResponse responseModel = new UserModelResponse();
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

	public void softDeleteById(Integer id, boolean isActive) throws Exception {

		Optional<User> userOptional = userRepo.findById(id);

		if (!userOptional.isPresent()) {
			throw new Exception("User does not exist");
		}
		User user = userOptional.get();

//	if (user.getIs_deleted() == 1) {
//		throw new Exception("User already deleted");
//	}
//
//	user.setIs_deleted(1);
//	userRepo.save(user);
		user.setIsDeleted((byte) (isActive ? 0 : 1));
		userRepo.save(user);
	}

	public UserModelResponse login(UserLoginModelRequest userRequestModel) throws Exception {
		String userName = userRequestModel.getMobileNumber();
		String password = userRequestModel.getPassword();

		try {
			User user = userRepo.findByLogin(userName, password);
			if (user.getIsDeleted() != 1) {
				// process the user

				UserModelResponse responseModel = new UserModelResponse();
				responseModel.setFullName(user.getFullName());
				responseModel.setEmail(user.getEmail());
				responseModel.setMobileNumber(user.getMobileNumber());
				responseModel.setDateOfBirth(user.getDateOfBirth());
				return responseModel;
			}
		} catch (Exception e) {
			log.error("Exception during login DB fetch: {}", e.getMessage(), e);
		}
		return null;
	}

	@Transactional
	public void forgotPassword(String userName, String newPassword) throws Exception {
		// Trim to remove any leading or trailing spaces
		userName = userName.trim();

		// Fix: Ensure it searches by email or mobile number correctly
		Optional<User> userOptional = userRepo.findByEmailOrMobileNumber(userName, userName);

		if (!userOptional.isPresent()) {
			throw new Exception("User not found with email or mobile number: " + userName);
		}

		// Update the password
		int updateCount = userRepo.forgotPassword(userName, newPassword);

		if (updateCount == 0) {
			throw new Exception("Failed to update password");
		}
	}

	public long countAllUser() {
		// TODO Auto-generated method stub
		return userRepo.countAllUsers();
	}
}