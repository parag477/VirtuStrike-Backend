package com.virtustrike.gaming.pvt.software.model.response;

import java.math.BigDecimal;
import java.sql.Timestamp;


import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;

import lombok.Data;


@Data
public class BookingdetailResponseModel {
	
	private int id;
    private String fullName;
    private String gameName;
    private String slotTime;
    private Timestamp slotDate;
    private Timestamp bookingDate;
    private int player;
    private BigDecimal price;
    private double totalPrice;
    private String centerName;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private String transactionId;
    private Timestamp paidAt;
	

    

    
}
