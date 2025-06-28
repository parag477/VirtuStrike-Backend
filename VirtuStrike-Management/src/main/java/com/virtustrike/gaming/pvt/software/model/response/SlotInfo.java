package com.virtustrike.gaming.pvt.software.model.response;

import java.text.SimpleDateFormat;
import java.util.Date;

import lombok.Data;
@Data
public class SlotInfo {
	private String slotTime;
    private String slotDate;

    public SlotInfo(String slotTime, Date date) {
        this.slotTime = slotTime;
        this.slotDate = new SimpleDateFormat("yyyy-MM-dd").format(date);
    }
}
