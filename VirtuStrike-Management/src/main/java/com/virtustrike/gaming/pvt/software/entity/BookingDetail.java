package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Entity
@Table(name = "booking_detail")
@NamedQuery(name = "BookingDetail.findAll", query = "SELECT b FROM BookingDetail b")
public class BookingDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "booking_date", columnDefinition = "datetime DEFAULT CURRENT_TIMESTAMP")
	private Date bookingDate;

	@Enumerated(EnumType.STRING)
	@Column(name = "booking_status", columnDefinition = "enum('COMPLETED','CONFIRMED','PENDING')")
	private BookingStatus bookingStatus;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "center_id")
	private Center center;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "game_id")
	private Game game;

	@Column(nullable = false)
	private int player;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "slot")
	private Slot slot;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "slot_date")
	private Date slotDate;



	@Column(name = "total_price", precision = 38, scale = 2)
	private BigDecimal totalPrice;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	

	@OneToMany(mappedBy = "bookingDetail", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Boking> bokings;

	// Enum for booking status
	public enum BookingStatus {
		COMPLETED,
		CONFIRMED,
		PENDING
	}
	
}