package com.virtustrike.gaming.pvt.software.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.virtustrike.gaming.pvt.software.entity.Center;
import com.virtustrike.gaming.pvt.software.service.CenterService;

@RestController
@RequestMapping("/admin/center")
@CrossOrigin(origins = "*")
public class CenterController {

	@Autowired
	private CenterService centerService;

	// Get All Centers
	@GetMapping("/all")
	@PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
	public ResponseEntity<Map<String, Object>> getAllCenters() {
		List<Center> centers = centerService.getAllCenters();

		// Return only ID and Name for drop-down (optional enhancement)
		List<Map<String, Object>> simpleList = new ArrayList<>();
		for (Center c : centers) {
			Map<String, Object> item = new HashMap<>();
			item.put("id", c.getId());
			item.put("name", c.getCenterName());
			simpleList.add(item);
		}

		Map<String, Object> response = new HashMap<>();
		response.put("data", simpleList);
		return ResponseEntity.ok(response);
	}
}