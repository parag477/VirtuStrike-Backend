package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "booking")
@NamedQuery(name = "Booking.findAll", query = "SELECT b FROM Booking b")
public class Booking implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	// Many-to-One association to BookingDetail
	@ManyToOne
	@JoinColumn(name = "booking_detail_id")
	private BookingDetail bookingDetail;

	// Many-to-One association to Payment
	@ManyToOne
	@JoinColumn(name = "payment_id")
	private Payment payment;
}