package com.virtustrike.gaming.pvt.software.service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.UserRole;
import com.virtustrike.gaming.pvt.software.model.request.UserLoginModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserLoginModelResponse;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRoleRepo;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserRoleRepo userRoleRepo;

    @Autowired
    private SmsService smsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private ConcurrentHashMap<String, String> loginOtpSessions = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, String> passwordResetSessions = new ConcurrentHashMap<>();

    @Override
    public int sendOtpForLogin(UserLoginModelRequest loginRequest) throws Exception {
        Optional<User> userOpt = userRepo.findByMobileNumber(loginRequest.getMobileNumber());
        if (userOpt.isEmpty()) throw new Exception("Invalid mobile number");

        User user = userOpt.get();
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new Exception("Invalid password");
        }

        if (user.getIsDeleted() == 1) {
            throw new Exception("User is deleted");
        }

        smsService.sendOtp(user.getMobileNumber());
        loginOtpSessions.put(user.getMobileNumber(), "PENDING");
        return user.getId();
    }

    @Override
    public UserLoginModelResponse verifyLoginOtp(String otp) throws Exception {
        for (String mobile : loginOtpSessions.keySet()) {
            if (smsService.verifyOtp(mobile, otp)) {
                loginOtpSessions.remove(mobile);

                User user = userRepo.findByMobileNumberAndIsDeleted(mobile, 0);
                if (user == null) throw new Exception("User not found");

                Optional<UserRole> userRole = userRoleRepo.findByUserIdAndIsDeleted(user.getId(), 0);
                String role = userRole.map(r -> r.getRole().getName()).orElse("USER");

                UserLoginModelResponse response = new UserLoginModelResponse();
                response.setUserId(user.getId());
                response.setFullName(user.getFullName());
                response.setEmail(user.getEmail());
                response.setMobileNumber(user.getMobileNumber());
                response.setRole(role);
                return response;
            }
        }
        throw new Exception("Invalid OTP or session expired");
    }

    @Override
    public void sendOtpToResetPassword(String mobileNumber, String newPassword) throws Exception {
        User user = userRepo.findByMobileNumberAndIsDeleted(mobileNumber, 0);
        if (user == null) throw new Exception("Mobile number not registered");

        smsService.sendOtp(mobileNumber);

        // Securely store encoded password temporarily
        String encodedPassword = passwordEncoder.encode(newPassword);
        passwordResetSessions.put(mobileNumber, encodedPassword);
    }


    @Override
    public void verifyOtpAndResetPassword(String mobileNumber, String otp, String newPassword) throws Exception {
        // OTP match
        if (!smsService.verifyOtp(mobileNumber, otp)) {
            throw new Exception("Invalid OTP or session expired");
        }

        User user = userRepo.findByMobileNumberAndIsDeleted(mobileNumber, 0);
        if (user == null) {
            throw new Exception("User not found");
        }

        // Encode new password and update
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);
        userRepo.save(user);

        // Clean up session (optional based on your session management)
        passwordResetSessions.remove(mobileNumber);
    }
}