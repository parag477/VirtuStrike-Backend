package com.virtustrike.gaming.pvt.software.converter.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class BookingDetailEntityToModel {

	
	//find by id
		public BookingdetailResponseModel convertBooking(BookingDetail bookingDetail) {
		    if (bookingDetail == null) return null;

		    BookingdetailResponseModel response = new BookingdetailResponseModel();
		    response.setId(bookingDetail.getId());

		    if (bookingDetail.getUser() != null) {
		        response.setFullName(bookingDetail.getUser().getFullName());
		    }

		    if (bookingDetail.getGame() != null) {
		        response.setGameName(bookingDetail.getGame().getName());
		        response.setPricePerHour(bookingDetail.getGame().getPricePerHour());
		    }

		    // Convert Date to LocalDate
		    if (bookingDetail.getSlotDate() != null) {
		        response.setSlotDate(bookingDetail.getSlotDate().toInstant()
		                .atZone(ZoneId.systemDefault())
		                .toLocalDate());
		    }

		    response.setBookingDate((Timestamp) bookingDetail.getBookingDate());
		    response.setPlayer(bookingDetail.getPlayer());

		    // Use stored totalPrice if available, otherwise calculate
		    if (bookingDetail.getTotalPrice() != null) {
		        response.setTotalPrice(bookingDetail.getTotalPrice().doubleValue());
		    } else if (response.getPricePerHour() != null) {
		        BigDecimal totalPrice = response.getPricePerHour().multiply(BigDecimal.valueOf(bookingDetail.getPlayer()));
		        response.setTotalPrice(totalPrice.doubleValue());
		    } else {
		        response.setTotalPrice(0.0);
		    }

		    if (bookingDetail.getCenter() != null) {
		        response.setCenterName(bookingDetail.getCenter().getCenterName());
		    }

		    // Slot time
		    if (bookingDetail.getSlot() != null) {
		        response.setSlotTime(bookingDetail.getSlot().getSlotTime());
		    }

		    return response;
		}

		
		
//	public List<BookingdetailResponseModel> findAllBookings(List<BookingDetail> content) {
//
//		List<BookingdetailResponseModel> responseList = new ArrayList<>();
//
//		for (BookingDetail booking : content) {
//			BookingdetailResponseModel response = new BookingdetailResponseModel();
//
//			// Booking basic info
//			response.setId(booking.getId());
//
//			// User Info
//			if (booking.getUser() != null) {
//				response.setFullName(booking.getUser().getFullName());
//			}
//
//			// Game Info
//			if (booking.getGame() != null) {
//				response.setGameName(booking.getGame().getName());
//				response.setPricePerHour(booking.getGame().getPricePerHour());
//			}
//
//			// Slot Info
//			if (booking.getSlot() != null) {
//				response.setSlotTime(booking.getSlot().getSlotTime());
//			}
//
//			// Dates
//			response.setSlotDate(booking.getSlotDate());
//			response.setBookingDate(booking.getBookingDate());
//
//			// Player count and total price
//			response.setPlayer(booking.getPlayer());
//			response.setTotalPrice(booking.getTotalPrice().doubleValue());
//
//			// Center
//			if (booking.getCenter() != null) {
//				response.setCenterName(booking.getCenter().getCenterName());
//			}
//
//			// Payment
//			if (booking.getPayment() != null) {
//				response.setPaymentStatus(booking.getPayment().getPaymentStatus());
//				response.setPaymentMethod(booking.getPayment().getPaymentMethod());
//				response.setTransactionId(booking.getPayment().getTransectionId());
//				response.setPaidAt(booking.getPayment().getPaidAt());
//			}
//
//			responseList.add(response);
//		}
//		return responseList;
//	}

	
//	//find by id
//		public BookingdetailResponseModel convertBooking(BookingDetail bookingDetail) {
//		    if (bookingDetail == null) return null;
//
//		    BookingdetailResponseModel response = new BookingdetailResponseModel();
//		    response.setId(bookingDetail.getId());
//
//		    if (bookingDetail.getUser() != null) {
//		        response.setFullName(bookingDetail.getUser().getFullName());
//		    }
//
//		    if (bookingDetail.getGame() != null) {
//		        response.setGameName(bookingDetail.getGame().getName());
//		        response.setPrice(bookingDetail.getGame().getPricePerHour());
//		    }
//
//		    response.setSlotDate(bookingDetail.getSlotDate());
//		    response.setBookingDate(bookingDetail.getBookingDate());
//		    response.setPlayer(bookingDetail.getPlayer());
//
//		    BigDecimal totalPrice = (response.getPrice() != null)
//		            ? response.getPrice().multiply(BigDecimal.valueOf(bookingDetail.getPlayer()))
//		            : BigDecimal.ZERO;
//		    response.setTotalPrice(totalPrice.doubleValue());
//
//		    if (bookingDetail.getCenter() != null) {
//		        response.setCenterName(bookingDetail.getCenter().getCenterName());
//		    }
//
//		    if (bookingDetail.getPayment() != null) {
//		        response.setPaymentStatus(bookingDetail.getPayment().getPaymentStatus());
//		        response.setPaymentMethod(bookingDetail.getPayment().getPaymentMethod());
//		        response.setTransactionId(bookingDetail.getPayment().getTransectionId());
//		        response.setPaidAt(bookingDetail.getPayment().getPaidAt());
//		    }
//
//		    return response;
//		}
//
//		
		
//	public BookingdetailResponseModel bookingconformation(BookingDetail data) {
//		if (data == null)
//			return null;
//
//		BookingdetailResponseModel response = new BookingdetailResponseModel();
//		response.setId(data.getId());
//
//		// Assuming BookingDetail has a User with full name
//		if (data.getUser() != null) {
//			response.setFullName(data.getUser().getFullName());
//		}
//
//		// Assuming BookingDetail has a Game entity
//		if (data.getGame() != null) {
//			response.setGameName(data.getGame().getName());
//			response.setPrice(data.getGame().getPricePerHour());
//		}
//
//		response.setSlotDate(data.getSlotDate());
//		response.setBookingDate(data.getBookingDate());
//		response.setPlayer(data.getPlayer());
//
//		// totalPrice = pricePerHour * player count (or fetched directly if stored)
//		BigDecimal totalPrice = (response.getPrice() != null)
//				? response.getPrice().multiply(BigDecimal.valueOf(data.getPlayer()))
//				: BigDecimal.ZERO;
//		response.setTotalPrice(totalPrice.doubleValue());
//
//		// Assuming BookingDetail has a Center entity
//		if (data.getCenter() != null) {
//			response.setCenterName(data.getCenter().getCenterName());
//		}
//
//		// Payment Details
//		if (data.getPayment() != null) {
//			response.setPaymentStatus(data.getPayment().getPaymentStatus());
//			response.setPaymentMethod(data.getPayment().getPaymentMethod());
//			response.setTransactionId(data.getPayment().getTransectionId());
//			response.setPaidAt(data.getPayment().getPaidAt());
//		}
//		return response;
//	}
}