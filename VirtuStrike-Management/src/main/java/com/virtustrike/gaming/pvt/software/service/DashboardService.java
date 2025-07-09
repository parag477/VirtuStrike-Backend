package com.virtustrike.gaming.pvt.software.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.UserEntityToModelConverter;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;

@Service
public class DashboardService {
	@Autowired
	private UserRepo userRepository;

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
}