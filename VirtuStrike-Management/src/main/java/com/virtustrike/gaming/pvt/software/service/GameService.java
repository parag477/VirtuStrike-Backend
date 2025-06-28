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
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.custom.impl.GameCustomRepoImpl;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class GameService {

	@Autowired
	private GameRepo gameRepo;

	@Autowired
	private CenterRepo centerRepo;

	@Autowired
	private GameEntityToModelConverter gameEntityToModelConverter;

	@Autowired
	private GameModelToEntityConverter gameModelToEntityConverter;

	@Autowired
	private GameCustomRepoImpl gameCustomRepo;

	public GameResponseModel addGame(GameAddRequestModel gameAddRequestModel) {
		Game gameToAdd = gameModelToEntityConverter.addGame(gameAddRequestModel);
		GameResponseModel response = gameEntityToModelConverter.findgame(gameToAdd);
		response.setImageUrl(extractPublicImageUrl(gameToAdd.getImageUrl()));
		return response;
	}

	public GameResponseModel updateGame(GameUpdateRequestModel gameUpdaterequestModel) throws Exception {
		Game updateGame = gameModelToEntityConverter.updateGame(gameUpdaterequestModel);
		GameResponseModel response = gameEntityToModelConverter.findgame(updateGame);
		response.setImageUrl(extractPublicImageUrl(updateGame.getImageUrl()));
		return response;
	}

	public List<GameResponseModel> findAllGames(Integer page, Integer size) {
		Page<Game> gamePage = gameRepo.findAll(PageRequest.of(page, size));
		List<GameResponseModel> gameResponseList = new ArrayList<>();

		for (Game game : gamePage.getContent()) {
			if ("INACTIVE".equalsIgnoreCase(game.getStatus().toString())) {
				continue;
			}

			GameResponseModel response = new GameResponseModel();
			response.setId(game.getId());

			if (game.getCenter() != null) {
				response.setCenterId(game.getCenter().getId());
				response.setCenterName(game.getCenter().getCenterName());
			}

			response.setName(game.getName());
			response.setDescription(game.getDescription());
			response.setPricePerHour(game.getPricePerHour());
			response.setMaxPlayers(game.getMaxPlayers());
			response.setStatus(game.getStatus());
			response.setCreatedAt(game.getCreatedAt());
			response.setImageUrl(extractPublicImageUrl(game.getImageUrl()));

			gameResponseList.add(response);
		}

		return gameResponseList;
	}

	public GameResponseModel updateGameStatus(Integer id, GameStatus status) {
		Game game = gameRepo.findById(id).orElseThrow(() -> new RuntimeException("Game not found with ID: " + id));

		game.setStatus(status);
		Game updated = gameRepo.save(game);
		GameResponseModel response = gameEntityToModelConverter.findgame(updated);
		response.setImageUrl(extractPublicImageUrl(updated.getImageUrl()));

		return response;
	}

	public List<GameResponseModel> filterGames(Integer centerId, String keyword, GameStatus status, Integer page,
			Integer size, String sortBy, Integer startdate, Integer enddate, String sortDir) {

		List<Game> filteredGames = gameCustomRepo.filterGames(centerId, keyword, status, page, size, startdate, enddate,
				sortBy, sortDir);

		List<GameResponseModel> responseList = new ArrayList<>();

		for (Game game : filteredGames) {
			GameResponseModel response = gameEntityToModelConverter.findgame(game);
			response.setImageUrl(extractPublicImageUrl(game.getImageUrl()));
			responseList.add(response);
		}

		return responseList;
	}

	public long countAllGames() {
		return gameRepo.countAllGames();
	}

	public long countFilteredGames(Integer centerId, String keyword, GameStatus status, Integer startDate,
			Integer endDate) {
		return gameCustomRepo.countFilteredGames(centerId, keyword, status, startDate, endDate);
	}

	// Utility Method to format clean image URL
	private String extractPublicImageUrl(String rawPath) {
		if (rawPath == null || rawPath.isEmpty())
			return null;
		String filename = rawPath.substring(rawPath.lastIndexOf("/") + 1);
		return "/GameImages/" + filename;
	}
}