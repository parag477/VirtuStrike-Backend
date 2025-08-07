package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.AdminCashBooking;

@Repository
public interface AdminCashBookingRepo extends JpaRepository<AdminCashBooking, Integer>  {
	
}