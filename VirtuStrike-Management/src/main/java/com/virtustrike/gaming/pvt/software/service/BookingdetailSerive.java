package com.virtustrike.gaming.pvt.software.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.BookingDetailEntityToModel;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.custom.BookingDetailsCustomRepo;
import com.virtustrike.gaming.pvt.software.repo.custom.impl.BookingDetailCustomRepoImpl;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class BookingdetailSerive {
	@Autowired
	private BookingDetailRepo bookingDetailRepo;
	@Autowired
	private BookingDetailCustomRepoImpl customRepo;
	@Autowired
	private BookingDetailEntityToModel bookingDetailEntityToModelConverter;

	public List<BookingdetailResponseModel> filterBookings(Integer centerId, LocalDate slotDate,
			PaymentStatus paymentStatus, Integer page, Integer size, String sortBy) throws Exception {

		log.info("Booking detail service: Filtering bookings");

		List<BookingDetail> bookingDetails = customRepo.filterBookings(centerId, slotDate, paymentStatus, page, size,
				sortBy);

		return bookingDetailEntityToModelConverter.findAllBookings(bookingDetails);
	}

	// find all
	public List<BookingdetailResponseModel> allBooking(Integer page, Integer size) {

		Page<BookingDetail> bookingdetails = bookingDetailRepo.findAll(PageRequest.of(page, size));
		return bookingDetailEntityToModelConverter.findAllBookings(bookingdetails.getContent());
	}
}