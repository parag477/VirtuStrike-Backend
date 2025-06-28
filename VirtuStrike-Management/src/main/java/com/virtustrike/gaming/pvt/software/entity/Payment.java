package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * The persistent class for the payment database table.
 * 
 */
@Data
@Entity
@NamedQuery(name = "Payment.findAll", query = "SELECT p FROM Payment p")
public class Payment implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	private BigDecimal amount;

//	@Column(name = "booking_id")
//	private int bookingId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "paid_at")
	private Date paidAt;

	@Column(name = "payment_method")
	private String paymentMethod;

	@Column(name = "payment_status")
	private String paymentStatus;

	@Column(name = "transection_id")
	private String transectionId;

	@OneToOne
	@JoinColumn(name = "booking_id", referencedColumnName = "id")
	private BookingDetail bookingDetail;

}