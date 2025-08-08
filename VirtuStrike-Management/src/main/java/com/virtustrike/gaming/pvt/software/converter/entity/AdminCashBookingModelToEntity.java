package com.virtustrike.gaming.pvt.software.converter.entity;

import java.util.ArrayList;
import java.util.List;

import com.virtustrike.gaming.pvt.software.entity.AdminCashBooking;
import com.virtustrike.gaming.pvt.software.model.response.AdminCashBookingResponseModel;

public class AdminCashBookingModelToEntity {

	public static AdminCashBookingResponseModel addbookingResponse(AdminCashBooking entity) {
		AdminCashBookingResponseModel response = new AdminCashBookingResponseModel();
		response.setId(entity.getId());
		response.setFullName(entity.getFullName());
		response.setMobileNumber(entity.getMobileNumber());
		response.setEmail(entity.getEmail());
		response.setGameName(entity.getGameName());
		response.setPrice(entity.getPrice());
		response.setPaymentMode(entity.getPaymentMode());
		response.setPlayers(entity.getPlayers());
		response.setSlotTiming(entity.getSlotTiming());
		response.setCreatedAt(entity.getCreatedAt());
		return response;
	}

	public static List<AdminCashBookingResponseModel> findall(List<AdminCashBooking> allBookings) {
		List<AdminCashBookingResponseModel> responseList = new ArrayList<>();

		for (AdminCashBooking booking : allBookings) {
			AdminCashBookingResponseModel response = addbookingResponse(booking);
			responseList.add(response);
		}

		return responseList;
	}
}