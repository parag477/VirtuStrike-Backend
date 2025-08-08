package com.virtustrike.gaming.pvt.software.repo;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.BookingSlot;
import com.virtustrike.gaming.pvt.software.entity.Slot;

@Repository
public interface BookingSlotRepo extends JpaRepository<BookingSlot, Integer> {
	
	boolean existsBySlotAndSlotDate(Slot slot, Timestamp slotDate);
	
	
	@Query("SELECT s.slotTime, COUNT(bs) " +
		       "FROM BookingSlot bs JOIN Slot s ON bs.slot.id = s.id " +
		       "GROUP BY s.slotTime ORDER BY COUNT(bs) DESC")
		List<Object[]> getSlotBookingStats();
}