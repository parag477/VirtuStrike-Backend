package com.virtustrike.gaming.pvt.software.converter.model;

import java.sql.Timestamp;

import com.virtustrike.gaming.pvt.software.entity.AdminCashBooking;
import com.virtustrike.gaming.pvt.software.model.request.AdminCashBookingRequest;

public class AdminCashBookingEntityToModel {

	public static AdminCashBooking adminCashBookingEntity(AdminCashBookingRequest request) {
        AdminCashBooking entity = new AdminCashBooking();
        entity.setFullName(request.getFullName());
        entity.setMobileNumber(request.getMobileNumber());
        entity.setEmail(request.getEmail());
        entity.setGameName(request.getGameName());
        entity.setPrice(request.getPrice());
        entity.setPlayers(request.getPlayers());
        entity.setSlotTiming(request.getSlotTiming());
        entity.setPaymentMode(request.getPaymentMode());
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }
}