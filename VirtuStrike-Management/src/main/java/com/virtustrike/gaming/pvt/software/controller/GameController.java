package com.virtustrike.gaming.pvt.software.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;
import com.virtustrike.gaming.pvt.software.model.request.GameAddRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.GameUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.GameResponseModel;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.GameService;
import com.virtustrike.gaming.pvt.software.service.S3Service;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/admin/game")
public class GameController {

	private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);

	@Autowired
	private GameService gameService;

	@Autowired
	private GameRepo gameRepo;

	@Autowired
	private S3Service s3Service;

	@Autowired
	private ObjectMapper objectMapper;

	@Operation(summary = "Add a game with photos", description = "Adds a new game with uploaded images")
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/addgameWithPhotos")
	public RestResponse addGameWithPhotos(@RequestParam("GameAddRequestModelJson") String addGameRequestModelJson,
			@RequestParam("gameImageFiles") List<MultipartFile> gameImageFiles,
			@RequestParam(value = "gameVideoFile", required = false) MultipartFile gameVideoFile) {
		List<String> imageUrls = new ArrayList<>();
		String videoUrl = null;

		try {
			GameAddRequestModel requestModel = objectMapper.readValue(addGameRequestModelJson,
					GameAddRequestModel.class);

			if (gameImageFiles != null && !gameImageFiles.isEmpty()) {
				for (MultipartFile image : gameImageFiles) {
					if (image.getSize() > s3Service.getFileMaxSize()) {
						return RestResponse.build().withError("Image size exceeds " + s3Service.getFileMaxSize());
					}
					String uploadedUrl = s3Service.uploadFile(image, true);
					imageUrls.add(uploadedUrl);
				}
				requestModel.setImageUrl(imageUrls);
			}

			if (gameVideoFile != null && !gameVideoFile.isEmpty()) {
				if (gameVideoFile.getSize() > s3Service.getFileMaxSize()) {
					return RestResponse.build().withError("Video size exceeds " + s3Service.getFileMaxSize());
				}

				String uploadedUrl = s3Service.uploadFile(gameVideoFile, false);
				List<String> videoUrls = new ArrayList<>();
				videoUrls.add(uploadedUrl);

				requestModel.setVideoUrl(videoUrls);
			}

			GameResponseModel response = gameService.addGame(requestModel);
			return RestResponse.build().withSuccess("Game added successfully", response);

		} catch (Exception e) {
			LOGGER.error("Error adding game: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to add game: " + e.getMessage());
		}
	}

	@Operation(summary = "Update game with image and video", description = "Updates game details with optional new media")
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping(value = "/updateWithMedia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public RestResponse updateGameWithMedia(
			@RequestPart("GameUpdateRequestModelJson") String updateGameRequestModelJson,
			@RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
			@RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {

		String newImageUrl = null;
		String newVideoUrl = null;

		try {
			GameUpdateRequestModel requestModel = objectMapper.readValue(updateGameRequestModelJson,
					GameUpdateRequestModel.class);

			Game existingGame = gameRepo.findById(requestModel.getId())
					.orElseThrow(() -> new RuntimeException("Game not found with ID: " + requestModel.getId()));

			if (imageFile != null && !imageFile.isEmpty()) {
				if (imageFile.getSize() > s3Service.getFileMaxSize()) {
					return RestResponse.build().withError("Image size exceeds " + s3Service.getFileMaxSize());
				}
				newImageUrl = s3Service.uploadFile(imageFile, true);
				requestModel.setImageUrl(Collections.singletonList(newImageUrl));
			}

			if (videoFile != null && !videoFile.isEmpty()) {
				if (videoFile.getSize() > s3Service.getFileMaxSize()) {
					return RestResponse.build().withError("Video size exceeds " + s3Service.getFileMaxSize());
				}
				newVideoUrl = s3Service.uploadFile(videoFile, false);
				requestModel.setVideoUrl(Collections.singletonList(newVideoUrl));
			}

			GameResponseModel updatedGame = gameService.updateGame(requestModel);
			return RestResponse.build().withSuccess("Game updated successfully", updatedGame);

		} catch (Exception e) {
			LOGGER.error("Failed to update game: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to update game: " + e.getMessage());
		}
	}

	@Operation(summary = "Fetch all games", description = "Fetches paginated list of all games")
	@PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
	@GetMapping(value = "/FindAllGames", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllGames(@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "5") Integer size, @RequestParam(required = false) GameStatus status) {

		LOGGER.info("Fetching all games - page: {}, size: {}", page, size);
		try {
			List<GameResponseModel> allGames = gameService.findAllGames(page, size);
			long totalCount = gameService.countAllGames();

			if (allGames.isEmpty()) {
				return RestResponse.build().withError("No games found.").withPageNumber(page).withPageSize(size)
						.withTotalRecords(totalCount).withData(allGames);
			}

			return RestResponse.build().withSuccess("Games fetched successfully.").withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalCount).withData(allGames);

		} catch (Exception e) {
			LOGGER.error("Error while fetching games: {}", e.getMessage(), e);
			return RestResponse.build().withError("An error occurred while fetching games: " + e.getMessage());
		}
	}

	@Operation(summary = "Fetch all games", description = "Fetches paginated list of all games")
	@GetMapping(value = "/FindAllGamesUser", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllGamesUser(@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "5") Integer size, @RequestParam(required = false) GameStatus status) {

		LOGGER.info("Fetching all games - page: {}, size: {}", page, size);
		try {
			List<GameResponseModel> allGames = gameService.findAllGamesUser(page, size);
			long totalCount = gameService.countAllGames();

			if (allGames.isEmpty()) {
				return RestResponse.build().withError("No games found.").withPageNumber(page).withPageSize(size)
						.withTotalRecords(totalCount).withData(allGames);
			}

			return RestResponse.build().withSuccess("Games fetched successfully.").withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalCount).withData(allGames);

		} catch (Exception e) {
			LOGGER.error("Error while fetching games: {}", e.getMessage(), e);
			return RestResponse.build().withError("An error occurred while fetching games: " + e.getMessage());
		}
	}

	@Operation(summary = "Update game status", description = "Updates the status of a game by ID")
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping(value = "/status/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse updateGameStatus(@PathVariable Integer id, @RequestParam GameStatus status) {

		LOGGER.info("Updating status of game ID: {} to {}", id, status);
		try {
			GameResponseModel updated = gameService.updateGameStatus(id, status);
			return RestResponse.build().withSuccess("Game status updated successfully", updated);
		} catch (Exception e) {
			LOGGER.error("Error updating game status: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	@Operation(summary = "Filter games", description = "Fetches games matching filter criteria")
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping(value = "/FindAllFilter", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getFilter(@RequestParam(required = false) Integer centerId,
			@RequestParam(required = false) String keyword, @RequestParam(required = false) GameStatus status,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "5") Integer size,
			@RequestParam(defaultValue = "createdAt") String sortBy, @RequestParam(required = false) Integer startdate,
			@RequestParam(required = false) Integer enddate, @RequestParam(defaultValue = "desc") String sortDir) {

		LOGGER.info(
				"Filtering games - page: {}, size: {}, centerId: {}, keyword: {}, status: {}, sortBy: {}, sortDir: {}",
				page, size, centerId, keyword, status, sortBy, sortDir);

		try {
			List<GameResponseModel> games = gameService.filterGames(centerId, keyword, status, page, size, sortBy,
					startdate, enddate, sortDir);

			long totalRecord = gameService.countFilteredGames(centerId, keyword, status, startdate, enddate);

			if (games.isEmpty()) {
				LOGGER.warn("No games found matching criteria");
				return RestResponse.build().withError("No games found matching the provided criteria")
						.withPageNumber(page).withPageSize(size).withTotalRecords(totalRecord).withData(games);
			}

			return RestResponse.build().withSuccess("Games fetched successfully").withPageNumber(page)
					.withPageSize(size).withTotalRecords(totalRecord).withData(games);

		} catch (Exception e) {
			LOGGER.error("Error fetching filtered games: {}", e.getMessage(), e);
			return RestResponse.build().withError("Failed to fetch games");
		}
	}

	@Operation(summary = "Get game by ID", description = "Fetches game details by game ID")
	@GetMapping(value = "/FindById/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getGameById(@PathVariable Integer id) {
		LOGGER.info("Fetching game by ID: {}", id);
		try {
			GameResponseModel game = gameService.getGameById(id);
			return RestResponse.build().withSuccess("Game fetched successfully", game);
		} catch (IllegalArgumentException e) {
			LOGGER.warn("Game not found with ID: {}", id);
			return RestResponse.build().withError(e.getMessage());
		} catch (Exception e) {
			LOGGER.error("Error fetching game by ID {}: {}", id, e.getMessage(), e);
			return RestResponse.build().withError("An unexpected error occurred");
		}
	}
}