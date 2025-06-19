package com.virtustrike.gaming.pvt.software.controller;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;

import com.virtustrike.gaming.pvt.software.model.request.GameAddRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.GameUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.GameResponseModel;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.response.RestResponse;
import com.virtustrike.gaming.pvt.software.service.FileService;
import com.virtustrike.gaming.pvt.software.service.GameService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/admin/game")
public class GameController {

	private final Logger LOGGER = LoggerFactory.getLogger(GameController.class);

	@Autowired
	private GameService gameService;

	@Autowired
	private FileService fileService;

	@Autowired
	private GameRepo gametRepo;

	@Autowired
	private ObjectMapper objectMapper;

//	public GameController(GameController gameService) {
//		LOGGER.info("game controller object created!");
//	}
//	

	@RequestMapping(method = RequestMethod.POST, value = "/admin/game/addgameWithPhotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "application/json")
	public RestResponse addGameWithPhotos(@RequestParam("GameAddRequestModelJson") String addGameRequestModelJson,
			@RequestParam("gameImageFiles") List<MultipartFile> gameImageFiles) throws IOException {

		List<String> imagePaths = new ArrayList<>();

		try {
			GameAddRequestModel requestModel = objectMapper.readValue(addGameRequestModelJson,
					GameAddRequestModel.class);
			LOGGER.info("Saving Game data with Game name: {}", requestModel.getName());

			if (gameImageFiles != null && !gameImageFiles.isEmpty()) {
				for (MultipartFile imageFile : gameImageFiles) {
					if (imageFile.getSize() > fileService.getFileMaxSize()) {
						return RestResponse.build().withError(
								"File size cannot be greater than: " + fileService.getFileMaxSize() + " bytes");
					}

					// Create Directory if not exists
					File uploadDir = new File("GameImages");
					if (!uploadDir.exists()) {
						uploadDir.mkdirs();
					}

					// Save each file and collect its path
					String imagePath = fileService.saveFile(imageFile.getBytes(), "GameImages",
							FilenameUtils.getExtension(imageFile.getOriginalFilename()));
					imagePaths.add(imagePath);
				}

				// If AddGameRequestModel has a List<String> imageUrls field
				requestModel.setImageUrl(imagePaths);
			}

			GameResponseModel response = gameService.addGame(requestModel);
			return RestResponse.build().withSuccess("Game added successfully", response);
		} catch (Exception e) {
			// Cleanup saved files if error occurs
			for (String path : imagePaths) {
				FileUtils.deleteQuietly(new File(path));
			}
			LOGGER.error("Failed to save Game due to: {}", e.getMessage(), e);
			return RestResponse.build().withError(e.getMessage());
		}
	}

	// update
	@PutMapping("/admin/game/update")
	public RestResponse updateGame(@RequestBody GameUpdateRequestModel requestModel) {
		LOGGER.info("Updating Game with ID: " + requestModel.getId());
		try {
			GameResponseModel updatedGame = gameService.updateGame(requestModel);
			return RestResponse.build().withSuccess("Product updated successfully", updatedGame);

		} catch (Exception e) {
			LOGGER.error("An error occurred while updating Game: {}", e.getMessage(), e);

			return RestResponse.build().withError(e.getMessage());

		}
	}

	// FIND ALL GAME
//	@GetMapping("/FindAllGames")
	@GetMapping("/admin/game/FindAllGames")

	public RestResponse getAllGames(@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "5") Integer size) {

		List<GameResponseModel> allGames = gameService.findAllGames(page, size);
		return RestResponse.build().withSuccess("Games fetched successfully", allGames);
	}

	// UPDATE GAME

	@PutMapping("/admin/game/status/{id}")
	public RestResponse updateGameStatus(@PathVariable Integer id, @RequestParam GameStatus status) {
		GameResponseModel updated = gameService.updateGameStatus(id, status);
		return RestResponse.build().withSuccess("Game status updated successfully", updated);
	}

//filter 
	@GetMapping("/admin/game/FindAllFilter")
	public RestResponse getFilter(@RequestParam(required = false) Integer centerId,
			@RequestParam(required = false) String keyword, @RequestParam(required = false) GameStatus status,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "5") Integer size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "createdAt") Integer startdate,
			@RequestParam(defaultValue = "createdAt") Integer enddate,
			@RequestParam(defaultValue = "desc") String sortDir) {

		LOGGER.info(
				"Fetching games by filter page:{}, size:{}, centerId:{}, status:{}, keyword:{}, sortBy:{}, sortDir:{}",
				page, size, centerId, status, keyword, sortBy, sortDir);

		try {
			List<GameResponseModel> gameResponseModels = gameService.filterGames(centerId, keyword, status, page, size,
					sortBy, startdate, enddate, sortDir);

			if (gameResponseModels == null || gameResponseModels.isEmpty()) {
				LOGGER.warn("No games found matching the provided criteria.");
				return RestResponse.build().withError("No games found matching the provided criteria.");
			}

			LOGGER.info("Found {} games matching the filter", gameResponseModels.size());
			return RestResponse.build().withSuccess("Game list found successfully").withPageNumber(page)
					.withPageSize(size).withData(gameResponseModels);

		} catch (Exception e) {
			LOGGER.error("Failed to find game list due to: {}", e.getMessage(), e);
			return RestResponse.build().withError("Something went wrong while fetching the games.");
		}
	}
}