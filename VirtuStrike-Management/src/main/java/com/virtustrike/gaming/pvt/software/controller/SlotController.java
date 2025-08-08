package com.virtustrike.gaming.pvt.software.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.entity.Slot.SlotStatus;
import com.virtustrike.gaming.pvt.software.model.request.AddSlotRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.SlotResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.SlotService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.log4j.Log4j2;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/slot")
@Log4j2
public class SlotController {

	@Autowired
	private SlotService slotService;

	// Add Slot
	@Operation(summary = "Add a new slot", description = "Adds a new slot to the system")
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse addSlot(@RequestBody AddSlotRequestModel addSlotRequestModel) {
		log.info("Adding new slot: {}", addSlotRequestModel);
		try {
			SlotResponseModel saved = slotService.addSlot(addSlotRequestModel);
			return RestResponse.build().withSuccess("Slot added successfully", saved);
		} catch (Exception e) {
			log.error("Error adding slot: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to add slot: " + e.getMessage());
		}
	}

	// Update Slot
	@Operation(summary = "Update slot", description = "Updates the slot time for a given slot ID")
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping(value = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse updateSlot(@RequestBody Slot slot) {
		log.info("Updating slot ID: {}", slot.getId());
		try {
			Slot updated = slotService.updateSlot(slot);
			return RestResponse.build().withSuccess("Slot updated successfully", updated);
		} catch (Exception e) {
			log.error("Error updating slot: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to update slot: " + e.getMessage());
		}
	}

	// Get Slot By ID
	@Operation(summary = "Get slot by ID", description = "Fetch slot details by ID")
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getSlotById(@PathVariable Integer id) {
		log.info("Fetching slot by ID: {}", id);
		try {
			Slot slot = slotService.getSlotById(id);
			return RestResponse.build().withSuccess("Slot fetched successfully", slot);
		} catch (Exception e) {
			log.error("Error fetching slot by ID: {}", e.getMessage(), e);
			return RestResponse.build().withError("Slot not found: " + e.getMessage());
		}
	}

	// Delete Slot By ID
	@Operation(summary = "Delete slot", description = "Deletes a slot by its ID")
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse deleteSlot(@PathVariable Integer id) {
		log.info("Deleting slot ID: {}", id);
		try {
			slotService.deleteSlot(id);
			return RestResponse.build().withSuccess("Slot deleted successfully").withData(id);
		} catch (Exception e) {
			log.error("Error deleting slot: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to delete slot: " + e.getMessage());
		}
	}

	// Find All Slots
	@Operation(summary = "Fetch all slots", description = "Retrieves all slots from the system")
	@PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
	@GetMapping(value = "/all", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllSlots() {
		log.info("Fetching all slots");
		try {
			List<Slot> slots = slotService.getAllSlots();
			if (slots.isEmpty()) {
				return RestResponse.build().withError("No slots found").withData(slots);
			}
			return RestResponse.build().withSuccess("Slots fetched successfully", slots);
		} catch (Exception e) {
			log.error("Error fetching slots: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to fetch slots: " + e.getMessage());
		}
	}

	// Toggle Slot Status
	@Operation(summary = "Activate/Deactivate slot", description = "Toggle slot active status by ID")
	@PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
	@PutMapping(value = "/{id}/status", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse toggleSlotStatus(@PathVariable Integer id, @RequestParam SlotStatus status) {
		log.info("Toggling slot ID: {} to status: {}", id, status);
		try {
			// SlotStatus slotStatus = SlotStatus.valueOf(status.toUpperCase());
			Slot updatedSlot = slotService.updateSlotStatus(id, status);
			return RestResponse.build().withSuccess("Slot status updated", updatedSlot);
		} catch (IllegalArgumentException e) {
			return RestResponse.build().withError("Invalid status. Use ACTIVE or INACTIVE.");
		} catch (Exception e) {
			log.error("Error updating slot status: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to update slot status: " + e.getMessage());
		}
	}
}