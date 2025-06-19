package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

/**
 * The persistent class for the boking database table.
 * 
 */
@Entity
@Data
@NamedQuery(name="Boking.findAll", query="SELECT b FROM Boking b")
public class Boking implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	//bi-directional many-to-one association to BookingDetail
//	@ManyToOne
//	@JoinColumn(name="boking_details_id")
//	private BookingDetail bookingDetail;

	//bi-directional many-to-one association to Payment
//	@ManyToOne
//	private Payment payment;
}