package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * The persistent class for the admin_cash_booking database table.
 * 
 */
@Entity
@Data
@Table(name="admin_cash_booking")
@NamedQuery(name="AdminCashBooking.findAll", query="SELECT a FROM AdminCashBooking a")
public class AdminCashBooking implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private int id;

	@Column(name="created_at")
	private Timestamp createdAt;

	private String email;

	@Column(name="full_name")
	private String fullName;

	@Column(name="game_name")
	private String gameName;

	@Column(name="mobile_number")
	private String mobileNumber;

	@Column(name="payment_mode")
	private String paymentMode;
	
	@Column(name="players")
	private int players;

	private BigDecimal price;

	@Column(name="slot_timing")
	private String slotTiming;
}