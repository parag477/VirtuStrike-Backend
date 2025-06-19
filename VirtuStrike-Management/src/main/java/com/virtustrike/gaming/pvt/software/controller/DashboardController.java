
package com.virtustrike.gaming.pvt.software.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.DashboardService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

	@Autowired
	private DashboardService dashboardService;

	// @RequestMapping(method = RequestMethod.GET, value = "/totalUsers", produces =
	// "application/json")
	@GetMapping("/total-users")
	public RestResponse getTotalUsers() {
		try {
			long totalUsers = dashboardService.totalUsers();
			return RestResponse.build().success("Total users fetched successfully", totalUsers);
		} catch (Exception e) {
			log.error("Error fetching total users: {}", e.getMessage(), e);
			return RestResponse.build().withError("Users not found");
		}
	}

	// Today Revenue
	// @GetMapping("/todayRevenue")
//	public RestResponse getTodayRevenue() {
//		try {
//			Double revenue = dashboardService.getTodayRevenue();
//			return RestResponse.build().success("Today's revenue fetched successfully", revenue);
//		} catch (Exception e) {
//			log.error("Error fetching today's revenue: {}", e.getMessage(), e);
//			return RestResponse.build().withError("Error fetching revenue");
//		}
//	}

	// Today Users
	@GetMapping("/todayUsers")

	public RestResponse getTodayUsers() {
		try {
			long todayUsers = dashboardService.getTodayRegisteredUsers();
			return RestResponse.build().success("Today's new user count", todayUsers);
		} catch (Exception e) {
			log.error("Error fetching today’s user count: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch today’s users");
		}
	}

	// RECENT REGISTERED USERS
	@GetMapping("/recentUsers")
	public RestResponse getRecentUsers(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size) {
		try {
			List<UserModelResponse> recentUsers = dashboardService.getRecentUsers(page, size);

			if (recentUsers.isEmpty()) {
				return RestResponse.build().success("No recent users found", List.of());
			}
			return RestResponse.build().success("Recent users fetched successfully", recentUsers);
		} catch (Exception e) {
			log.error("Error fetching recent users: {}", e.getMessage(), e);
			return RestResponse.build().withError("Error fetching recent users");
		}
	}
}