package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.model.request.UserSignupModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.response.config.RestResponce;
import com.virtustrike.gaming.pvt.software.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // Public access - User signup does not require login
    @Operation(summary = "Register a new user", description = "Registers a new user by saving the provided user details")
    @PostMapping(value = "/sign-up", consumes = "application/json", produces = "application/json")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody UserSignupModelRequest userModelRequest) {
        log.info("User Signup: Attempting to register user with email: {}", userModelRequest.getEmail());

        try {
            userService.signup(userModelRequest);
            log.info("User Signup: Successfully registered.");
            return ResponseEntity.ok(RestResponce.build().data(userModelRequest).success(200)
                    .message("User registered successfully.").getResponse());
        } catch (Exception e) {
            log.error("User Signup: Failed due to: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(RestResponce.build().error(500)
                    .message("User signup failed. Reason: " + e.getMessage()).getResponse());
        }
    }

    // Only ADMIN can fetch all users
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Fetch paginated list of users", description = "Retrieves all user details in a paginated format using page number and page size")
    @GetMapping(value = "/findAllUser", produces = "application/json")
    public RestResponse findAllUser(@RequestParam("page") Integer page, @RequestParam("size") Integer size) {

        log.info("Fetch Users: page={}, size={}", page, size);

        try {
            List<UserModelResponse> userResponseModel = userService.findAllUser(page, size);
            long totalUserCount = userService.countAllUser();

            if (userResponseModel.isEmpty()) {
                return RestResponse.build().withError("No users found.").withPageNumber(page).withPageSize(size)
                        .withTotalRecords(totalUserCount).withData(userResponseModel);
            }

            return RestResponse.build().withSuccess("Users fetched successfully.").withPageNumber(page)
                    .withPageSize(size).withTotalRecords(totalUserCount).withData(userResponseModel);

        } catch (Exception e) {
            log.error("Fetch Users: Error occurred - {}", e.getMessage(), e);
            return RestResponse.build().withError("An error occurred while fetching users: " + e.getMessage());
        }
    }

    // Only ADMIN can soft-delete users
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Soft delete or restore a user by ID", description = "Updates the active status of a user. If status=0, user will be inactive; otherwise, active.")
    @DeleteMapping(value = "/soft-delete", produces = "application/json")
    public ResponseEntity<Map<String, Object>> softDeleteById(@RequestParam("id") Integer id,
                                                              @RequestParam(required = false) Integer status) {
        try {
            boolean isActive = (status == null || status == 0);
            userService.softDeleteById(id, isActive);
            return ResponseEntity.ok(RestResponce.build().data(id).success(200)
                    .message("User status updated successfully.").getResponse());
        } catch (Exception e) {
            log.error("Soft Delete: Failed to update status for user ID {}:", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    RestResponce.build().error(500).message("Failed to update user status. Reason: " + e.getMessage()).getResponse());
        }
    }
}