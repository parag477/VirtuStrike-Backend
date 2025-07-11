package com.virtustrike.gaming.pvt.software.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;
import com.virtustrike.gaming.pvt.software.model.request.GameAddRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.GameUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.GameResponseModel;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.FileService;
import com.virtustrike.gaming.pvt.software.service.GameService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/admin/game")
public class GameController {

	private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);

	@Autowired
	private GameService gameService;

	@Autowired
	private FileService fileService;

	@Autowired
	private ObjectMapper objectMapper;

	// Add Game With Images And Video
	@Operation(summary = "Add a game with photos", description = "Adds a new game with uploaded images")
	@PostMapping("/addgameWithPhotos")
	public RestResponse addGameWithPhotos(@RequestParam("GameAddRequestModelJson") String addGameRequestModelJson,
			@RequestParam("gameImageFiles") List<MultipartFile> gameImageFiles,
			@RequestParam(value = "gameVideoFile", required = false) MultipartFile gameVideoFile) {

		List<String> imagePaths = new ArrayList<>();
		String savedVideoPath = null;

		try {
			GameAddRequestModel requestModel = objectMapper.readValue(addGameRequestModelJson,
					GameAddRequestModel.class);

			// Handle image uploads
			if (gameImageFiles != null && !gameImageFiles.isEmpty()) {
				for (MultipartFile imageFile : gameImageFiles) {
					if (imageFile.getSize() > fileService.getFileMaxSize()) {
						return RestResponse.build()
								.withError("Image file size exceeds limit: " + fileService.getFileMaxSize() + " bytes");
					}

					String fullPath = fileService.saveFile(imageFile.getBytes(), "GameImages",
							FilenameUtils.getExtension(imageFile.getOriginalFilename()));
					String fileName = FilenameUtils.getName(fullPath);
					String publicUrl = "/media/images/" + fileName;
					imagePaths.add(publicUrl);
				}
				requestModel.setImageUrl(imagePaths);
			}

			// Handle video upload
			if (gameVideoFile != null && !gameVideoFile.isEmpty()) {
				if (gameVideoFile.getSize() > fileService.getFileMaxSize()) {
					return RestResponse.build()
							.withError("Video file size exceeds limit: " + fileService.getFileMaxSize() + " bytes");
				}

				String videoFullPath = fileService.saveFile(gameVideoFile.getBytes(), "GameVideos",
						FilenameUtils.getExtension(gameVideoFile.getOriginalFilename()));
				String videoFileName = FilenameUtils.getName(videoFullPath);
				savedVideoPath = "/media/videos/" + videoFileName;
				requestModel.setVideoUrl(savedVideoPath);
			}

			GameResponseModel response = gameService.addGame(requestModel);
			return RestResponse.build().withSuccess("Game added successfully", response);

		} catch (Exception e) {

			// Cleanup uploaded files if error occurs
			imagePaths.forEach(path -> FileUtils.deleteQuietly(new File("storage" + path)));
			if (savedVideoPath != null) {
				FileUtils.deleteQuietly(new File("storage" + savedVideoPath));
			}
			LOGGER.error("Failed to save game: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	// Game Updates
	@Operation(summary = "Update game", description = "Updates game details using provided data")
	@PutMapping(value = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse updateGame(@RequestBody GameUpdateRequestModel requestModel) {
		LOGGER.info("Updating game with ID: {}", requestModel.getId());
		try {
			GameResponseModel updatedGame = gameService.updateGame(requestModel);
			return RestResponse.build().withSuccess("Game updated successfully", updatedGame);
		} catch (Exception e) {
			LOGGER.error("Error updating game: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	// Find All Games
	@Operation(summary = "Fetch all games", description = "Fetches paginated list of all games")
	@GetMapping(value = "/FindAllGames", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllGames(@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "5") Integer size, @RequestParam(required = false) GameStatus status) {

		LOGGER.info("Fetching all games - page: {}, size: {}", page, size);
		try {
			List<GameResponseModel> allGames = gameService.findAllGames(page, size);
			long totalCount = gameService.countAllGames(); // Service method to get total game count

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

	// Find All Games User
	@Operation(summary = "Fetch all games", description = "Fetches paginated list of all games")
	@GetMapping(value = "/FindAllGamesUser", produces = MediaType.APPLICATION_JSON_VALUE)
	public RestResponse getAllGamesUser(@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "5") Integer size, @RequestParam(required = false) GameStatus status) {

		LOGGER.info("Fetching all games - page: {}, size: {}", page, size);
		try {
			List<GameResponseModel> allGames = gameService.findAllGamesUser(page, size);
			long totalCount = gameService.countAllGames(); // Service method to get total game count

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

	// Status {ID}
	@Operation(summary = "Update game status", description = "Updates the status of a game by ID")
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

	// Filter All Games
	@Operation(summary = "Filter games", description = "Fetches games matching filter criteria")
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

	// Get Game By ID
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