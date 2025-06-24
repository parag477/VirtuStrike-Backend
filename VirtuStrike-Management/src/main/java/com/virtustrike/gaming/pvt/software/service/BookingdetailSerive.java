package com.virtustrike.gaming.pvt.software.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.BookingDetailEntityToModel;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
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

		log.info(
				"BookingDetailService: Filtering bookings with centerId={}, slotDate={}, paymentStatus={}, page={}, size={}, sortBy={}",
				centerId, slotDate, paymentStatus, page, size, sortBy);

		List<BookingDetail> bookingDetails = customRepo.filterBookings(centerId, slotDate, paymentStatus, page, size,
				sortBy);

		return bookingDetailEntityToModelConverter.findAllBookings(bookingDetails);
	}

	public List<BookingdetailResponseModel> allBooking(Integer page, Integer size) {
		log.info("BookingDetailService: Fetching all bookings - page: {}, size: {}", page, size);

		Page<BookingDetail> bookingDetailsPage = bookingDetailRepo.findAll(PageRequest.of(page, size));

		return bookingDetailEntityToModelConverter.findAllBookings(bookingDetailsPage.getContent());
	}

	public long countAllbookingDetail() {

		return bookingDetailRepo.countAllBookings();
	}

	public long countFilteredBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus) {
		return customRepo.countFilteredBookings(centerId, slotDate, paymentStatus);
	}

//	public BookingdetailResponseModel findById(Integer bookingId) {
//		BookingDetail bookingDetail = bookingDetailRepo.;
//		return bookingDetailEntityToModelConverter.convertBooking(bookingDetail);
//	}

	public BookingdetailResponseModel findById(Integer bookingId) {
		Optional<BookingDetail> optional = bookingDetailRepo.findById(bookingId);

		if (!optional.isPresent()) {
			return null;
		}

		return bookingDetailEntityToModelConverter.convertBooking(optional.get());
	}
}
