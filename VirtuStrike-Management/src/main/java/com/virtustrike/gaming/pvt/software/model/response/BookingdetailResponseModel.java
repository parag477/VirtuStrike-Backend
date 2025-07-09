package com.virtustrike.gaming.pvt.software.model.response;

import java.util.Date;
import java.util.List;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;

import lombok.Data;

@Data
public class BookingdetailResponseModel {
    private int id;
    private String fullName;
    private String gameName;
    private List<String> slotTime;
    private Date slotDate;
    private Date bookingDate;
    private int player;
    private Double pricePerHour;
    private double totalPrice;
    private String centerName;
    private BookingStatus bookingStatus;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private String transactionId;
}