package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "slot") 
public class Slot {

    @Id
    private int id;

    @Column(name = "slot_time")
    private String slotTime;
}