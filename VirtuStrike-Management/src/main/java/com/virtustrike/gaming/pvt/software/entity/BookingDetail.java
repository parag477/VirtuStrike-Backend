package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "booking_detail")
@Data
public class BookingDetail implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "slot") // references `slot` column which holds FK to Slot table
	private Slot slot;

	@Column(name = "booking_date")
	private Timestamp bookingDate;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "center_id")
	private Center center;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "game_id")
	private Game game;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "payment_id")
	private Payment payment;

	@Column(name = "slot_date")
	private Timestamp slotDate;

	@Column(name = "booking_Status")
	@Enumerated(EnumType.STRING)
	private BookingStatus status;

	@Column(name = "total_price", precision = 38, scale = 2)
	private BigDecimal totalPrice;

	@Column(name = "player", nullable = false)
	private Integer player;

	public enum BookingStatus {
		COMPLETED, CONFIRMED, PENDING
	}
}