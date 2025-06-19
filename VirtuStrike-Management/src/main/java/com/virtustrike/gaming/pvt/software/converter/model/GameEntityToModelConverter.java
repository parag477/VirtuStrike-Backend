package com.virtustrike.gaming.pvt.software.converter.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;


import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.model.response.GameResponseModel;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class GameEntityToModelConverter {

	// FIND ALL GAMES
	public List<GameResponseModel> findAllGames(List<Game> allGames) {

		List<GameResponseModel> gameResponseList = new ArrayList<>();

		for (Game game : allGames) {
			log.debug("Fetched Game ID: " + game.getId() + ", Status: " + game.getStatus());

			// Skip if status is ACTIVE (like AVAILABLE in product)
			// if ("ACTIVE".equals(game.getStatus().toString())) {
			// continue;
			// }

			GameResponseModel response = new GameResponseModel();
			response.setId(game.getId());
			if (game.getCenter() != null) {
				response.setCenterId(game.getCenter().getId());
				response.setCenterName(game.getCenter().getCenterName()); // Optional
			}
			response.setName(game.getName());
			response.setDescription(game.getDescription());
			response.setPricePerHour(game.getPricePerHour());
			response.setMaxPlayers(game.getMaxPlayers());
			response.setStatus(game.getStatus());
			response.setImageUrl(game.getImageUrl());
			response.setCreatedAt(game.getCreatedAt());

			gameResponseList.add(response);
		}
		return gameResponseList;
	}

	// find Game
	public GameResponseModel findgame(Game gameToAdd) {

		log.debug("Fetched Game ID: " + gameToAdd.getId());
		log.debug("Fetched Game Status: " + gameToAdd.getStatus());

		GameResponseModel response = new GameResponseModel();
		response.setId(gameToAdd.getId());
		response.setName(gameToAdd.getName());
		response.setDescription(gameToAdd.getDescription());
		response.setPricePerHour(gameToAdd.getPricePerHour());
		response.setMaxPlayers(gameToAdd.getMaxPlayers());
		if (gameToAdd.getCenter() != null) {
			response.setCenterId(gameToAdd.getCenter().getId());
			response.setCenterName(gameToAdd.getCenter().getCenterName()); // Assuming Center has a name
		}

		response.setStatus(gameToAdd.getStatus());
		response.setImageUrl(gameToAdd.getImageUrl());
		response.setCreatedAt(gameToAdd.getCreatedAt());

		// If center is a full object

		return response;
	}
}