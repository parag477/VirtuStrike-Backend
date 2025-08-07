package com.virtustrike.gaming.pvt.software.controller;

import com.virtustrike.gaming.pvt.software.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/media")
public class MediaController {

	private final S3Service s3Service;

	public MediaController(S3Service s3Service) {
		this.s3Service = s3Service;
	}

	// Upload an image or video
	@PostMapping("/upload")
	public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
			@RequestParam("isImage") boolean isImage) {
		try {
			String fileUrl = s3Service.uploadFile(file, isImage);
			return ResponseEntity.ok(fileUrl);
		} catch (Exception e) {
			return ResponseEntity.status(500).body("Upload failed: " + e.getMessage());
		}
	}

	// Get direct URL of a file
	@GetMapping("/url")
	public ResponseEntity<String> getFileUrl(@RequestParam("fileName") String fileName) {
		String fileUrl = s3Service.getFileUrl(fileName);
		return ResponseEntity.ok(fileUrl);
	}
}