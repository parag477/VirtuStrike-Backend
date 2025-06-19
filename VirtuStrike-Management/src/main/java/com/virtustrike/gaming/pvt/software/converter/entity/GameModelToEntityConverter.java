package com.virtustrike.gaming.pvt.software.converter.entity;

import java.util.List;
import java.util.Optional;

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
	private CenterRepo centerRepo; // Assuming you have a center table for center_id

	private final Logger LOGGER = LoggerFactory.getLogger(GameController.class);

    //add game
	public Game addGame(GameAddRequestModel gameAddRequestModel) {

		// Optional: check if game already exists by name at the same center
		List<Game> existingGames = gameRepo.findByNameAndCenterId(gameAddRequestModel.getName(),
				gameAddRequestModel.getCenterId());
		if (!existingGames.isEmpty()) {
			throw new RuntimeException("Game already exists with name: " + gameAddRequestModel.getName()
					+ " at center ID: " + gameAddRequestModel.getCenterId());
		}

		// Optional: check if center exists
		Optional<Center> center = centerRepo.findById(gameAddRequestModel.getCenterId());
		if (center.isEmpty()) {
			throw new RuntimeException("Center not found with ID: " + gameAddRequestModel.getCenterId());
		}

		Game game = new Game();
		game.setName(gameAddRequestModel.getName());
		game.setDescription(gameAddRequestModel.getDescription());
		game.setPricePerHour(gameAddRequestModel.getPricePerHour());
		game.setMaxPlayers(gameAddRequestModel.getMaxPlayers());
		game.setCenter(center.get());

		if (gameAddRequestModel.getImageUrl() != null) {
			game.setImageUrl(String.join(",", gameAddRequestModel.getImageUrl()));
		}
		// game.setImageUrl(addGameRequestModel.getImageUrl());
		Game savedgame = gameRepo.save(game);
		return savedgame;
	}

	public Game updateGame(GameUpdateRequestModel requestModel) {

		Game existingGame = gameRepo.findById(requestModel.getId())
				.orElseThrow(() -> new RuntimeException("Game not found with ID: " + requestModel.getId()));
		// Update only non-null fields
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
			existingGame.setImageUrl(requestModel.getImageUrl()); // Update image URLs
		}
		Game updatedGame = gameRepo.save(existingGame);

		return updatedGame;
	}
}