package com.virtustrike.gaming.pvt.software.converter.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.BookingSlot;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class BookingDetailEntityToModel {
	
	  // Convert Booking
	  public BookingdetailResponseModel convertBooking(BookingDetail booking) {
	        BookingdetailResponseModel response = new BookingdetailResponseModel();

	        response.setId(booking.getId());
	        response.setFullName(booking.getUser().getFullName());
	        response.setGameName(booking.getGame().getName());
	        response.setSlotDate(booking.getSlots().get(0).getSlotDate());
	        response.setBookingDate(booking.getBookingDate());
	        response.setPlayer(booking.getPlayer());
	        response.setPricePerHour(booking.getGame().getPricePerHour().doubleValue());
	        response.setTotalPrice(booking.getTotalPrice());
	        response.setCenterName(booking.getCenter().getCenterName());
	        response.setBookingStatus(booking.getBookingStatus());

	        // Set slot times
	        List<String> slotTimes = booking.getSlots().stream()
	                .map(bs -> bs.getSlot().getSlotTime())
	                .toList();
	        response.setSlotTime(slotTimes);

	        // Payment info
	        if (booking.getPayment() != null) {
	            response.setPaymentStatus(booking.getPayment().getPaymentStatus());
	            response.setPaymentMethod(booking.getPayment().getPaymentMethod());
	            response.setTransactionId(booking.getPayment().getTransactionId());
	        }
	        return response;
	    }

	  // Find All Bookings
	  public List<BookingdetailResponseModel> findAllBookings(List<BookingDetail> bookings) {
		    List<BookingdetailResponseModel> responseList = new ArrayList<>();

		    for (BookingDetail booking : bookings) {
		        BookingdetailResponseModel response = new BookingdetailResponseModel();

		        // Booking Info
		        response.setId(booking.getId());
		        response.setBookingDate(booking.getBookingDate());
		        response.setPlayer(booking.getPlayer());
		        response.setTotalPrice(booking.getTotalPrice());
		        response.setBookingStatus(booking.getBookingStatus());

		        // User Info
		        if (booking.getUser() != null) {
		            response.setFullName(booking.getUser().getFullName());
		        }

		        // Game Info
		        if (booking.getGame() != null) {
		            response.setGameName(booking.getGame().getName());
		            if (booking.getGame().getPricePerHour() != null) {
		                response.setPricePerHour(booking.getGame().getPricePerHour().doubleValue());
		            }
		        }

		        // Center Info
		        if (booking.getCenter() != null) {
		            response.setCenterName(booking.getCenter().getCenterName());
		        }

		        // Slot Info
		        if (booking.getSlots() != null && !booking.getSlots().isEmpty()) {
		            List<String> slotTimes = new ArrayList<>();
		            Date slotDate = null;

		            for (BookingSlot bs : booking.getSlots()) {
		                if (bs.getSlot() != null && bs.getSlot().getSlotTime() != null) {
		                    slotTimes.add(bs.getSlot().getSlotTime());
		                }

		                if (slotDate == null && bs.getSlotDate() != null) {
		                    slotDate = bs.getSlotDate();
		                }
		            }

		            response.setSlotTime(slotTimes);
		            response.setSlotDate(slotDate);
		        }

		        // Payment Info
		        if (booking.getPayment() != null) {
		            response.setPaymentStatus(booking.getPayment().getPaymentStatus());
		            response.setPaymentMethod(booking.getPayment().getPaymentMethod());
		            response.setTransactionId(booking.getPayment().getTransactionId());
		        }

		        responseList.add(response);
		    }

		    return responseList;
		}


//	    public BookingdetailResponseModel convertBooking(BookingDetail booking) {
//	        if (booking == null) return null;
//
//	        BookingdetailResponseModel response = new BookingdetailResponseModel();
//	        response.setId(booking.getId());
//
//	        // User Info
//	        if (booking.getUser() != null) {
//	            response.setFullName(booking.getUser().getFullName());
//	        }
//
//	        // Game Info
//	        if (booking.getGame() != null) {
//	            response.setGameName(booking.getGame().getName());
//	            response.setPricePerHour(BigDecimal.valueOf(booking.getGame().getPricePerHour()));
//	        }
//
//	        // Booking Date
//	        response.setBookingDate(booking.getBookingDate());
//
//	        // Players
//	        response.setPlayer(booking.getPlayer());
//
//	        // Total Price
//	        if (booking.getTotalPrice() != null) {
//	            response.setTotalPrice(booking.getTotalPrice().doubleValue());
//	        } else if (response.getPricePerHour() != null) {
//	            BigDecimal total = response.getPricePerHour().multiply(BigDecimal.valueOf(booking.getPlayer()));
//	            response.setTotalPrice(total.doubleValue());
//	        } else {
//	            response.setTotalPrice(0.0);
//	        }
//
//	        // Center Info
//	        if (booking.getCenter() != null) {
//	            response.setCenterName(booking.getCenter().getCenterName());
//	        }
//
//	        // Multi-slot Info
//	        if (booking.getSlots() != null && !booking.getSlots().isEmpty()) {
//	            StringBuilder slotTimes = new StringBuilder();
//	            LocalDate slotDate = null;
//
//	            for (BookingSlot bs : booking.getSlots()) {
//	                if (bs.getSlot() != null) {
//	                    if (slotTimes.length() > 0) slotTimes.append(", ");
//	                    slotTimes.append(bs.getSlot().getSlotTime());
//	                }
//
//	                if (bs.getSlotDate() != null && slotDate == null) {
//	                    slotDate = bs.getSlotDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//	                }
//	            }
//
//	            response.setSlotTime(slotTimes.toString());
//	            if (slotDate != null) {
//	                response.setSlotDate(java.sql.Date.valueOf(slotDate));
//	            }
//	        }
//
//	        // Booking Status
//	        response.setBookingStatus(booking.getBookingStatus());
//
//	        // Payment Info
//	        if (booking.getPayment() != null) {
//	            response.setPaymentStatus(booking.getPayment().getPaymentStatus());
//	            response.setPaymentMethod(booking.getPayment().getPaymentMethod());
//	            response.setTransactionId(booking.getPayment().getTransectionId());
//	        }
//
//	        return response;
//	    }
	}