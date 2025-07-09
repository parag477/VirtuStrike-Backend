package com.virtustrike.gaming.pvt.software.repo;

import java.sql.Timestamp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.BookingSlot;
import com.virtustrike.gaming.pvt.software.entity.Slot;

@Repository
public interface BookingSlotRepo extends JpaRepository<BookingSlot, Integer> {
	
	boolean existsBySlotAndSlotDate(Slot slot, Timestamp slotDate);
}