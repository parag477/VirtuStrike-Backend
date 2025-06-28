package com.virtustrike.gaming.pvt.software.repo;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.Slot;

@Repository
public interface BookingDetailRepo extends JpaRepository<BookingDetail, Integer> {

	@Query("SELECT COUNT(b) FROM BookingDetail b")
	long countAllBookings();

//	Optional<BookingDetail> findBySlotAndSlotDateAndStatusNot(Slot slot, Timestamp slotDateTimestamp,
//			BookingStatus status);
//
//	Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot, Timestamp slotDateTimestamp,
//			BookingStatus completed);

	Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot, Date slotDate, BookingDetail.BookingStatus bookingStatus);
}