package com.virtustrike.gaming.pvt.software.controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.model.response.DashboardResponseRevenue;
import com.virtustrike.gaming.pvt.software.model.response.DashboardResponseView;
import com.virtustrike.gaming.pvt.software.model.response.HeatmapResponse;
import com.virtustrike.gaming.pvt.software.model.response.MostPlayedChartResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserEngagementChartResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.DashboardService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

	@Autowired
	private DashboardService dashboardService;

	// End-point to fetch total user count in the system
	@Operation(summary = "Get total users", description = "Fetches the total number of users registered in the system.")
	@GetMapping(value = "/total-users", produces = "application/json")
	public RestResponse getTotalUsers() {
		log.info("Fetching total users count");
		try {
			long totalUsers = dashboardService.totalUsers();
			return RestResponse.build().success("Total users fetched successfully.", totalUsers);
		} catch (Exception e) {
			log.error("Error fetching total users: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch total users. Please try again later.");
		}
	}

	// End-point to fetch today's registered user count
	@Operation(summary = "Get today's new users", description = "Fetches the number of users registered today.")
	@GetMapping(value = "/todayUsers", produces = "application/json")
	public RestResponse getTodayUsers() {
		log.info("Fetching today's registered user count");
		try {
			long todayUsers = dashboardService.getTodayRegisteredUsers();
			return RestResponse.build().success("Today's user count fetched successfully.", todayUsers);
		} catch (Exception e) {
			log.error("Error fetching today's user count: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch today's user count. Please try again later.");
		}
	}

	// End-point to fetch a paginated list of recent users (last 2 days)
	@Operation(summary = "Get recent registered users", description = "Fetches a paginated list of users registered in the last 2 days.")
	@GetMapping(value = "/recentUsers", produces = "application/json")
	public RestResponse getRecentUsers(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size) {

		log.info("Fetching recent users - page: {}, size: {}", page, size);

		try {
			// Get recent users from last 2 days
			List<UserModelResponse> recentUsers = dashboardService.getRecentUsers(page, size);

			// Count only recent users
			long totalRecord = dashboardService.countRecentUsers();

			if (recentUsers.isEmpty()) {
				return RestResponse.build().success("No recent users found in the last 2 days.", List.of())
						.withPageNumber(page).withPageSize(size).withTotalRecords(totalRecord);
			}

			return RestResponse.build().success("Recent users fetched successfully.", recentUsers).withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalRecord);

		} catch (Exception e) {
			log.error("Error fetching recent users: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch recent users. Please try again later.");
		}
	}

	@GetMapping(value = "/maxPlayerCount", produces = "application/json")
	public RestResponse maxPlayersCount() {

		try {
			DashboardResponseView response = dashboardService.maxPlayerAnalytics();
			log.info("response", response);

			return RestResponse.build().success("Recent users fetched successfully.", response);

		} catch (Exception e) {
			log.error("Error fetching recent users: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch recent users. Please try again later.");
		}
	}

	@GetMapping("/analytics/revenue-summary")
	public RestResponse getRevenueSummary() {
		try {
			DashboardResponseRevenue response = dashboardService.getRevenueAnalytics();
			return RestResponse.build().success("Revenue summary fetched", response);
		} catch (Exception e) {
			log.error("Error fetching revenue summary: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch revenue summary");
		}
	}

	@GetMapping("/analytics/most-played-games")
	public RestResponse getMostPlayedGames() {
		try {
			MostPlayedChartResponse response = dashboardService.getMostPlayedGamesChartData();
			return RestResponse.build().success("Most played games fetched", response);
		} catch (Exception e) {
			log.error("Error fetching game analytics: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch game analytics");
		}
	}

	@GetMapping("/analytics/slot-bookings")
	public RestResponse getSlotBookingAnalytics() {
		try {
			DashboardResponseRevenue response = dashboardService.getSlotBookingAnalytics();
			return RestResponse.build().success("Slot booking analytics fetched", response);
		} catch (Exception e) {
			log.error("Error fetching slot analytics: {}", e.getMessage(), e);
			return RestResponse.build().withError("Unable to fetch slot booking stats.");
		}
	}

	@GetMapping("/analytics/user-engagement-trend")
	public RestResponse getUserEngagementTrend() {
		try {
			UserEngagementChartResponse response = dashboardService.getUserEngagementAnalytics();
			return RestResponse.build().success("User engagement trend fetched", response);
		} catch (Exception e) {
			log.error("Error fetching engagement trend: {}", e.getMessage());
			return RestResponse.build().withError("Unable to fetch engagement trend");
		}
	}

	@GetMapping("/analytics/bookings-daily")
	public RestResponse getDailyBookings(@RequestParam(defaultValue = "7") int days) {
		try {
			DashboardResponseRevenue response = dashboardService.getDailyBookingTrend(days);
			return RestResponse.build().success("Daily bookings fetched", response);
		} catch (Exception e) {
			log.error("Error fetching daily booking stats: {}", e.getMessage());
			return RestResponse.build().withError("Unable to fetch booking trend");
		}
	}

	@GetMapping("/analytics/game-slot-heatmap")
	public RestResponse getGameSlotPopularity() {
		try {
			HeatmapResponse response = dashboardService.getGameSlotPopularityHeatmap();
			return RestResponse.build().success("Game-slot heatmap data fetched", response);
		} catch (Exception e) {
			log.error("Error fetching heatmap: {}", e.getMessage());
			return RestResponse.build().withError("Unable to fetch game-slot popularity heatmap.");
		}
	}
}