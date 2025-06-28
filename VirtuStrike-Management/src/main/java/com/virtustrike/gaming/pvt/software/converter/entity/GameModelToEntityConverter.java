package com.virtustrike.gaming.pvt.software.converter.entity;

import java.io.File;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.controller.GameController;
import com.virtustrike.gaming.pvt.software.entity.Center;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.model.request.GameAddRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.GameUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class GameModelToEntityConverter {

	@Autowired
	private GameRepo gameRepo;

	@Autowired
	private CenterRepo centerRepo;

	private final Logger LOGGER = LoggerFactory.getLogger(GameController.class);

	private String extractFileNameOnly(String fullPath) {
	    return new File(fullPath).getName();
	}
	
	// ADD GAMES
	public Game addGame(GameAddRequestModel gameAddRequestModel) {
		// Check if game with same name already exists at the center
		List<Game> existingGames = gameRepo.findByNameAndCenterId(gameAddRequestModel.getName(),
				gameAddRequestModel.getCenterId());

		if (!existingGames.isEmpty()) {
			throw new RuntimeException("Game already exists with name: " + gameAddRequestModel.getName()
					+ " at center ID: " + gameAddRequestModel.getCenterId());
		}

		// Check if center exists
		Center center = centerRepo.findById(gameAddRequestModel.getCenterId()).orElseThrow(
				() -> new RuntimeException("Center not found with ID: " + gameAddRequestModel.getCenterId()));

		Game game = new Game();
		game.setName(gameAddRequestModel.getName());
		game.setDescription(gameAddRequestModel.getDescription());
		game.setPricePerHour(gameAddRequestModel.getPricePerHour());
		game.setMaxPlayers(gameAddRequestModel.getMaxPlayers());
		game.setCenter(center);

		if (gameAddRequestModel.getImageUrl() != null) {
			game.setImageUrl(String.join(",", gameAddRequestModel.getImageUrl()));
		}
		return gameRepo.save(game);
	}

	// UPDATE GAME
	public Game updateGame(GameUpdateRequestModel requestModel) {
		Game existingGame = gameRepo.findById(requestModel.getId())
				.orElseThrow(() -> new RuntimeException("Game not found with ID: " + requestModel.getId()));

		if (requestModel.getName() != null) {
			existingGame.setName(requestModel.getName());
		}

		if (requestModel.getDescription() != null) {
			existingGame.setDescription(requestModel.getDescription());
		}

		if (requestModel.getPricePerHour() != null) {
			existingGame.setPricePerHour(requestModel.getPricePerHour());
		}

		if (requestModel.getMaxPlayers() != null) {
			existingGame.setMaxPlayers(requestModel.getMaxPlayers());
		}

		if (requestModel.getCenterId() != null) {
			Center center = centerRepo.findById(requestModel.getCenterId())
					.orElseThrow(() -> new RuntimeException("Center not found with ID: " + requestModel.getCenterId()));
			existingGame.setCenter(center);
		}

		if (requestModel.getStatus() != null) {
			existingGame.setStatus(Game.GameStatus.valueOf(requestModel.getStatus()));
		}

		if (requestModel.getImageUrl() != null && !requestModel.getImageUrl().isEmpty()) {
			existingGame.setImageUrl(extractFileNameOnly(requestModel.getImageUrl()));
		}
		return gameRepo.save(existingGame);
	}
}