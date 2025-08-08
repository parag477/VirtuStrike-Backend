package com.virtustrike.gaming.pvt.software.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.entity.Slot.SlotStatus;
import com.virtustrike.gaming.pvt.software.model.request.AddSlotRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.SlotResponseModel;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class SlotService {
	@Autowired
	private SlotRepo slotRepo;

	// Add a new slot to the system
	public SlotResponseModel addSlot(AddSlotRequestModel addSlotRequestModel) {
		Slot slot = new Slot();
		slot.setSlotTime(addSlotRequestModel.getSlotTime());
		Slot savedSlot = slotRepo.save(slot);
		SlotResponseModel response = new SlotResponseModel();
		response.setId(slot.getId());
		response.setSlotTime(savedSlot.getSlotTime());
		return response;
	}

	// Updates slot time for a given slot ID
	public Slot updateSlot(Slot slot) {
		Slot existing = slotRepo.findById(slot.getId())
				.orElseThrow(() -> new RuntimeException("Slot not found with ID: " + slot.getId()));
		existing.setSlotTime(slot.getSlotTime());
		return slotRepo.save(existing);
	}

	// Retrieves a slot by its ID
	public Slot getSlotById(Integer id) {
		return slotRepo.findById(id).orElseThrow(() -> new RuntimeException("Slot not found with ID: " + id));
	}

	// Deletes a slot by its ID
	public void deleteSlot(Integer id) {
		if (!slotRepo.existsById(id)) {
			throw new RuntimeException("Slot not found with ID: " + id);
		}
		slotRepo.deleteById(id);
	}

	// Fetches all available slots
	public List<Slot> getAllSlots() {
		return slotRepo.findAll();
	}

	// Updates the status of a specific slot
	public Slot updateSlotStatus(Integer id, SlotStatus status) throws Exception {
		Slot slot = slotRepo.findById(id).orElseThrow(() -> new Exception("Slot not found with ID: " + id));

		// If current status and requested status are same
		if (slot.getStatus() == status) {
			throw new Exception("Slot is already " + status.name());
		}
		slot.setStatus(status);
		return slotRepo.save(slot);
	}
}