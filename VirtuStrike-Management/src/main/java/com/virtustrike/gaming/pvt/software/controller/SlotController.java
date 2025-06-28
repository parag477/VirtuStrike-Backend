package com.virtustrike.gaming.pvt.software.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;

@RestController
@RequestMapping("/slot")
@CrossOrigin(origins = "*")
public class SlotController {

	@Autowired
	private SlotRepo slotRepo;

	// GET simplified slot data for dropdown
	@GetMapping("/all")
	public ResponseEntity<Map<String, Object>> getAllSlots() {
		List<Slot> slots = slotRepo.findAll();

		List<Map<String, Object>> simpleList = new ArrayList<>();
		for (Slot s : slots) {
			Map<String, Object> item = new HashMap<>();
			item.put("id", s.getId());
			item.put("slotTime", s.getSlotTime());
			simpleList.add(item);
		}

		Map<String, Object> response = new HashMap<>();
		response.put("data", simpleList);
		return ResponseEntity.ok(response);
	}
}