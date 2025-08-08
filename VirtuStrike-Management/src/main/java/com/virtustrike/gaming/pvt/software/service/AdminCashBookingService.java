package com.virtustrike.gaming.pvt.software.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.entity.AdminCashBookingModelToEntity;
import com.virtustrike.gaming.pvt.software.converter.model.AdminCashBookingEntityToModel;
import com.virtustrike.gaming.pvt.software.entity.AdminCashBooking;
import com.virtustrike.gaming.pvt.software.model.request.AdminCashBookingRequest;
import com.virtustrike.gaming.pvt.software.model.response.AdminCashBookingResponseModel;
import com.virtustrike.gaming.pvt.software.repo.AdminCashBookingRepo;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AdminCashBookingService {

	@Autowired
	private AdminCashBookingRepo bookingRepo;

	public AdminCashBookingResponseModel addBooking(AdminCashBookingRequest request) {
		AdminCashBooking entity = AdminCashBookingEntityToModel.adminCashBookingEntity(request);
		AdminCashBooking saved = bookingRepo.save(entity);

		return AdminCashBookingModelToEntity.addbookingResponse(saved);
	}

	public List<AdminCashBookingResponseModel> findAllBookings() {
		List<AdminCashBooking> allBookings = bookingRepo.findAll();
		return AdminCashBookingModelToEntity.findall(allBookings);
	}

	public AdminCashBookingResponseModel findBookingById(int id) {
		Optional<AdminCashBooking> optionalBooking = bookingRepo.findById(id);

		if (optionalBooking.isPresent()) {
			AdminCashBooking booking = optionalBooking.get();
			return AdminCashBookingModelToEntity.addbookingResponse(booking);
		} else {
			throw new EntityNotFoundException("Booking with ID " + id + " not found.");
		}
	}
}