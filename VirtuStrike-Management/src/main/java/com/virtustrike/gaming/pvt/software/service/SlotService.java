package com.virtustrike.gaming.pvt.software.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;

@Service
public class SlotService {

	@Autowired
	private SlotRepo slotRepo;

	public List<Slot> getAllSlots() {
		return slotRepo.findAll();
	}
}