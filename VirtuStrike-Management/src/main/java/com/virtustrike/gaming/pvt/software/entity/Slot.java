package com.virtustrike.gaming.pvt.software.entity;

import java.sql.Time;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "slot") // ✅ Use actual table name from your DB
public class Slot {

    @Id
    private int id;

    @Column(name = "slot_time")
    private String slotTime;
}