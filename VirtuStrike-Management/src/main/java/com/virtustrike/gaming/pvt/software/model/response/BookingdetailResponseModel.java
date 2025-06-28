package com.virtustrike.gaming.pvt.software.model.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data
public class BookingdetailResponseModel {
	private int id;
    private String fullName;
    private String gameName;
    private String slotTime;
    private LocalDate slotDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private Date bookingDate;
    private int player;
    private BigDecimal pricePerHour;
    private double totalPrice;
    private String centerName;
 


    private List<SlotInfo> slots;
}