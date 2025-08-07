package com.virtustrike.gaming.pvt.software.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.UserEntityToModelConverter;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.response.DashboardResponseRevenue;
import com.virtustrike.gaming.pvt.software.model.response.DashboardResponseView;
import com.virtustrike.gaming.pvt.software.model.response.HeatmapResponse;
import com.virtustrike.gaming.pvt.software.model.response.MostPlayedChartResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserEngagementChartResponse;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.BookingSlotRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;

@Service
public class DashboardService {
	@Autowired
	private UserRepo userRepository;
	
	@Autowired
	private GameRepo gameRepo;

	@Autowired
	private BookingDetailRepo bookingDetailRepo;
	@Autowired
	private BookingSlotRepo bookingSlotRepo;
	
	@Autowired
	private UserEntityToModelConverter userEntityToModelConverter;

	// Get Recent Users
	public List<UserModelResponse> getRecentUsers(int page, int size) {
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
		
		Page<User> userPage = userRepository.findAll(pageRequest);

		return userEntityToModelConverter.findAllUsers(userPage.getContent());
	}

	// Total Users
	public long totalUsers() {
		return userRepository.count();
	}

	// public Double getTodayRevenue() {
	// LocalDate today = LocalDate.now();
	// LocalDateTime startOfDay = today.atStartOfDay();
	// LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

	// Double totalRevenue = orderRepository.sumTotalAmountBetween(startOfDay,
	// endOfDay);
	// Double totalRevenue =
	// bookingDetailsRepo.sumSuccessfulBookingRevenueToday(startOfDay, endOfDay);

	// return totalRevenue != null ? totalRevenue : 0.0;
	// }

	// Get Today Registered Users
	public long getTodayRegisteredUsers() {
		return userRepository.countUsersRegisteredToday();
	}

	// Count All Booking Detail
	public long countAllbookingDetail() {
		return userRepository.countUsersRegisteredToday();
	}

	// Count Recent Users
	public long countRecentUsers() {
		LocalDateTime fromDate = LocalDateTime.now().minusDays(2);
		return userRepository.countByCreatedAtAfter(fromDate);
	}
	
	public DashboardResponseView maxPlayerAnalytics() {

		DashboardResponseView responseView = new DashboardResponseView();

		List<Integer> labels = Arrays.asList(4, 6);

		List<Integer> series = new ArrayList<>();

		for (Integer label : labels) {

			Integer count = gameRepo.countByMaxPlayers(label);
			series.add(count);
		}

		responseView.setLabels(labels);
		responseView.setSeries(series);

		return responseView;

	}
	
	public DashboardResponseRevenue getRevenueAnalytics() {
	    List<String> labels = Arrays.asList("DAY", "WEEK", "MONTH", "YEAR");
	    List<Number> series = new ArrayList<>();

	    Double dayRevenue = bookingDetailRepo.getTodayRevenue();
	    Double weekRevenue = bookingDetailRepo.getRevenueSince(LocalDateTime.now().minusDays(6));
	    Double monthRevenue = bookingDetailRepo.getRevenueSince(LocalDateTime.now().minusMonths(1));
	    Double yearRevenue = bookingDetailRepo.getRevenueSince(LocalDateTime.now().minusYears(1));

	    series.add(dayRevenue != null ? dayRevenue : 0);
	    series.add(weekRevenue != null ? weekRevenue : 0);
	    series.add(monthRevenue != null ? monthRevenue : 0);
	    series.add(yearRevenue != null ? yearRevenue : 0);

	    DashboardResponseRevenue response = new DashboardResponseRevenue ();
	    response.setLabels(labels);
	    response.setSeries(series);

	    return response;
	}

	public MostPlayedChartResponse getMostPlayedGamesChartData() {
	    List<Object[]> raw = bookingDetailRepo.getMostPlayedGamesChartData();

	    List<String> labels = new ArrayList<>();
	    List<Number> playCounts = new ArrayList<>();
	    List<Number> revenues = new ArrayList<>();

	    for (Object[] row : raw) {
	        labels.add((String) row[0]);
	        playCounts.add((Long) row[1]);
	        revenues.add(row[2] != null ? (Double) row[2] : 0.0);
	    }

	    return new MostPlayedChartResponse(labels, playCounts, revenues);

	}


	public DashboardResponseRevenue getSlotBookingAnalytics() {
	    List<Object[]> data = bookingSlotRepo.getSlotBookingStats();

	    List<String> labels = new ArrayList<>();
	    List<Number> series = new ArrayList<>();

	    for (Object[] row : data) {
	        String slotTime = (String) row[0];
	        Long count = (Long) row[1];

	        labels.add(slotTime);
	        series.add(count);
	    }

	    DashboardResponseRevenue response = new DashboardResponseRevenue();
	    response.setLabels(labels);
	    response.setSeries(series);

	    return response;
	}
	
	public UserEngagementChartResponse getUserEngagementAnalytics() {
	    List<String> labels = List.of("Today", "This Week", "This Month", "This Year");

	    List<Integer> loginSeries = List.of(
	        userRepository.countLoggedInToday(),
	        userRepository.countLoggedInThisWeek(),
	        userRepository.countLoggedInThisMonth(),
	        userRepository.countLoggedInThisYear()
	    );

	    List<Integer> playSeries = List.of(
	        bookingDetailRepo.countPlayedToday(),
	        bookingDetailRepo.countPlayedThisWeek(),
	        bookingDetailRepo.countPlayedThisMonth(),
	        bookingDetailRepo.countPlayedThisYear()
	    );

	    return new UserEngagementChartResponse(labels, loginSeries, playSeries);
	}


	public DashboardResponseRevenue getDailyBookingTrend(int days) {
	    LocalDateTime fromDate = LocalDateTime.now().minusDays(days - 1);
	    List<Object[]> data = bookingDetailRepo.getBookingCountByDate(fromDate);

	    List<String> labels = new ArrayList<>();
	    List<Number> series = new ArrayList<>();

	    // Fill 0s for missing dates
	    Map<LocalDate, Long> dateMap = new HashMap<>();
	    for (Object[] row : data) {
	        LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
	        Long count = (Long) row[1];
	        dateMap.put(date, count);
	    }

	    for (int i = 0; i < days; i++) {
	        LocalDate date = LocalDate.now().minusDays(days - 1 - i);
	        labels.add(date.toString());
	        series.add(dateMap.getOrDefault(date, 0L));
	    }

	    DashboardResponseRevenue response = new DashboardResponseRevenue();
	    response.setLabels(labels);
	    response.setSeries(series);
	    return response;
	}

	
	public HeatmapResponse getGameSlotPopularityHeatmap() {
	    List<Object[]> rows = bookingDetailRepo.getGameSlotHeatmapData();

	    // Use LinkedHashSet to preserve order
	    Set<String> slotLabels = new LinkedHashSet<>();
	    Set<String> gameLabels = new LinkedHashSet<>();

	    // Map: Game -> (Slot -> Count)
	    Map<String, Map<String, Integer>> heatmapMap = new LinkedHashMap<>();

	    for (Object[] row : rows) {
	        String gameName = (String) row[0];
	        String slotTime = (String) row[1];
	        Long count = (Long) row[2];

	        gameLabels.add(gameName);
	        slotLabels.add(slotTime);

	        heatmapMap.computeIfAbsent(gameName, k -> new HashMap<>())
	                  .put(slotTime, count.intValue());
	    }

	    // Prepare matrix
	    List<List<Integer>> matrix = new ArrayList<>();
	    for (String game : gameLabels) {
	        Map<String, Integer> slotMap = heatmapMap.getOrDefault(game, new HashMap<>());
	        List<Integer> row = new ArrayList<>();
	        for (String slot : slotLabels) {
	            row.add(slotMap.getOrDefault(slot, 0));
	        }
	        matrix.add(row);
	    }

	    HeatmapResponse response = new HeatmapResponse();
	    response.setXAxis(new ArrayList<>(slotLabels));
	    response.setYAxis(new ArrayList<>(gameLabels));
	    response.setDataMatrix(matrix);

	    return response;
	}
}