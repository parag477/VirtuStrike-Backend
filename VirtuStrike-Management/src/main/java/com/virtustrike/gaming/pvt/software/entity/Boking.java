package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

/**
 * The persistent class for the boking database table.
 */
@Data
@Entity  // ✅ This is required for JPA to treat it as an entity
@Table(name = "boking")
@NamedQuery(name="Boking.findAll", query="SELECT b FROM Boking b")
public class Boking implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Optional but recommended for auto-increment
	private int id;

	// Many-to-One association to BookingDetail
	@ManyToOne
	@JoinColumn(name = "booking_id")
	private BookingDetail bookingDetail;

	// Many-to-One association to Payment
	
	@ManyToOne
	@JoinColumn(name = "payment_id")
	private Payment payment;

}