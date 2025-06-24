package com.virtustrike.gaming.pvt.software.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.UserEntityToModelConverter;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.response.UserModelResponse;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;

@Service
public class DashboardService {
	@Autowired
	private UserRepo userRepository;
	@Autowired
	private BookingDetailRepo bookingDetailsRepo;

	@Autowired
	private UserEntityToModelConverter userEntityToModelConverter;

	public List<UserModelResponse> getRecentUsers(int page, int size) {
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<User> userPage = userRepository.findAll(pageRequest);

		return userEntityToModelConverter.findAllUsers(userPage.getContent());
	}

	public long totalUsers() {
		return userRepository.count(); // counts all rows in user table
	}

//	public Double getTodayRevenue() {
//	    LocalDate today = LocalDate.now();
//	    LocalDateTime startOfDay = today.atStartOfDay();
//	    LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
//
//	   // Double totalRevenue = orderRepository.sumTotalAmountBetween(startOfDay, endOfDay);
//	    Double totalRevenue = bookingDetailsRepo.sumSuccessfulBookingRevenueToday(startOfDay, endOfDay);
//
//	    return totalRevenue != null ? totalRevenue : 0.0;
//	}

	public long getTodayRegisteredUsers() {
		return userRepository.countUsersRegisteredToday();
	}

	public long countAllbookingDetail() {
		
		return userRepository.countUsersRegisteredToday();
	}

	public long countRecentUsers() {
		  LocalDateTime fromDate = LocalDateTime.now().minusDays(2);
		    return userRepository.countByCreatedAtAfter(fromDate);
	}
}