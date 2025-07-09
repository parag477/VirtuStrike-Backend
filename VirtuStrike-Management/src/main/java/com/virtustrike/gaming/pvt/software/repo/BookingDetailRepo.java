package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;

@Repository
public interface BookingDetailRepo extends JpaRepository<BookingDetail, Integer> {

	@Query("SELECT COUNT(b) FROM BookingDetail b")
	long countAllBookings();

    // Optional<BookingDetail> findBySlotAndSlotDateAndStatusNot(Slot slot,  Date slotDate,  BookingDetail.BookingStatus bookingStatus );
 
	// Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot, Date slotDate, BookingStatus bookingStatus);
  
	// Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot, Date slotDate, BookingDetail.BookingStatus bookingStatus);	
}