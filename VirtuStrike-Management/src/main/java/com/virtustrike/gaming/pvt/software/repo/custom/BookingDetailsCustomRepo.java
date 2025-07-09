package com.virtustrike.gaming.pvt.software.repo.custom;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;

public interface BookingDetailsCustomRepo {

//	public List<BookingDetail> filterBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus,
//			Integer page, Integer size, String sortBy);
//	public long countFilteredBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus);

	List<BookingDetail> filterBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword,
			Integer page, Integer size, String sortBy);

	long countFilteredBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword);
}