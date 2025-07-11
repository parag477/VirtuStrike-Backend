package com.virtustrike.gaming.pvt.software.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.entity.GameModelToEntityConverter;
import com.virtustrike.gaming.pvt.software.converter.model.GameEntityToModelConverter;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;
import com.virtustrike.gaming.pvt.software.model.request.GameAddRequestModel;
import com.virtustrike.gaming.pvt.software.model.request.GameUpdateRequestModel;
import com.virtustrike.gaming.pvt.software.model.response.GameResponseModel;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.custom.GameCustomRepo;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class GameService {

	@Autowired
	private GameRepo gameRepo;

	@Autowired
	private GameEntityToModelConverter gameEntityToModelConverter;

	@Autowired
	private GameModelToEntityConverter gameModelToEntityConverter;

	@Autowired
	private GameCustomRepo gameCustomRepo;

	// Add Game
	public GameResponseModel addGame(GameAddRequestModel gameAddRequestModel) {
		Game gameToAdd = gameModelToEntityConverter.addGame(gameAddRequestModel);
		GameResponseModel response = gameEntityToModelConverter.findgame(gameToAdd);
		return response;
	}

	// Update Game
	public GameResponseModel updateGame(GameUpdateRequestModel gameUpdaterequestModel) throws Exception {
		Game updateGame = gameModelToEntityConverter.updateGame(gameUpdaterequestModel);
		GameResponseModel response = gameEntityToModelConverter.findgame(updateGame);
		return response;
	}

	// Find All Games
	public List<GameResponseModel> findAllGames(Integer page, Integer size) {
		Page<Game> gamePage = gameRepo.findAll(PageRequest.of(page, size));
		List<GameResponseModel> gameResponseList = new ArrayList<>();

		
		for (Game game : gamePage.getContent()) {

			GameResponseModel response = new GameResponseModel();
			response.setId(game.getId());

			if (game.getCenter() != null) {
				response.setCenterId(game.getCenter().getId());
				response.setCenterName(game.getCenter().getCenterName());
			}
			response.setName(game.getName());
			response.setDescription(game.getDescription());
			response.setPricePerHour(game.getPricePerHour());
			response.setMinPlayers(game.getMinPlayers());
			response.setMaxPlayers(game.getMaxPlayers());
			response.setStatus(game.getStatus());
			response.setStory(game.getStory());
			response.setImageUrl(game.getImageUrl());
			response.setVideoUrl(game.getVideoUrl());
			response.setCreatedAt(game.getCreatedAt());
			gameResponseList.add(response);
		}
		return gameResponseList;
	}
	public List<GameResponseModel> findAllGamesUser(Integer page, Integer size) {
		Page<Game> gamePage = gameRepo.findAll(PageRequest.of(page, size));
		List<GameResponseModel> gameResponseList = new ArrayList<>();

		
		for (Game game : gamePage.getContent()) {
			if ("INACTIVE".equalsIgnoreCase(game.getStatus().toString()))
					continue;
			GameResponseModel response = new GameResponseModel();
			response.setId(game.getId());

			if (game.getCenter() != null) {
				response.setCenterId(game.getCenter().getId());
				response.setCenterName(game.getCenter().getCenterName());
			}
			response.setName(game.getName());
			response.setDescription(game.getDescription());
			response.setPricePerHour(game.getPricePerHour());
			response.setMinPlayers(game.getMinPlayers());
			response.setMaxPlayers(game.getMaxPlayers());
			response.setStatus(game.getStatus());
			response.setStory(game.getStory());
			response.setImageUrl(game.getImageUrl());
			response.setVideoUrl(game.getVideoUrl());
			response.setCreatedAt(game.getCreatedAt());
			gameResponseList.add(response);
		}
		return gameResponseList;
	}
	
	// Update Game Status
	public GameResponseModel updateGameStatus(Integer id, GameStatus status) {
		Game game = gameRepo.findById(id).orElseThrow(() -> new RuntimeException("Game not found with ID: " + id));

		game.setStatus(status);
		Game updated = gameRepo.save(game);
		return gameEntityToModelConverter.findgame(updated);
	}

	// Filter Game
	public List<GameResponseModel> filterGames(Integer centerId, String keyword, GameStatus status, Integer page,
			Integer size, String sortBy, Integer startdate, Integer enddate, String sortDir) {

		List<Game> filteredGames = gameCustomRepo.filterGames(centerId, keyword, status, page, size, startdate, enddate,
				sortBy, sortDir);
		return gameEntityToModelConverter.findAllGames(filteredGames);
	}

	// Count All Games
	public long countAllGames() {
		return gameRepo.countAllGames();
	}

	// Count Filtered Games
	public long countFilteredGames(Integer centerId, String keyword, GameStatus status, Integer startDate,
			Integer endDate) {
		return gameCustomRepo.countFilteredGames(centerId, keyword, status, startDate, endDate);
	}

	// Get Game By ID
	public GameResponseModel getGameById(Integer id) {
		Game game = gameRepo.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + id));

		GameResponseModel response = new GameResponseModel();
		response.setId(game.getId());
		response.setName(game.getName());
		response.setDescription(game.getDescription());

		if (game.getCenter() != null) {
			response.setCenterId(game.getCenter().getId());
			response.setCenterName(game.getCenter().getCenterName());
		}
		response.setStatus(game.getStatus());
		response.setStory(game.getStory());
		response.setImageUrl(game.getImageUrl());
		response.setVideoUrl(game.getVideoUrl());
		response.setCreatedAt(game.getCreatedAt());
		return response;
	}
}