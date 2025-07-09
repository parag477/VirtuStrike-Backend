package com.virtustrike.gaming.pvt.software.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.file.*;

@RestController
@RequestMapping("/media")
public class MediaController {

	// Serve Image
	@GetMapping("/images/{filename:.+}")
	public ResponseEntity<Resource> serveImage(@PathVariable String filename) {
		return serveFile("storage/GameImages", filename);
	}

	// Serve Video
	@GetMapping("/videos/{filename:.+}")
	public ResponseEntity<Resource> serveVideo(@PathVariable String filename) {
		return serveFile("storage/GameVideos", filename);
	}

	// Serve File
	private ResponseEntity<Resource> serveFile(String folderPath, String filename) {
		try {
			Path filePath = Paths.get(folderPath).resolve(filename).normalize();
			Resource resource = new UrlResource(filePath.toUri());

			if (!resource.exists()) {
				return ResponseEntity.notFound().build();
			}

			MediaType mediaType = MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM);

			return ResponseEntity.ok().contentType(mediaType).body(resource);

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}
}