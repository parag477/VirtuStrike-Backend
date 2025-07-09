package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "slot")
public class Slot {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Column(name = "slot_time")
	private String slotTime;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private SlotStatus status;

	public enum SlotStatus {
		ACTIVE, INACTIVE
	}
}