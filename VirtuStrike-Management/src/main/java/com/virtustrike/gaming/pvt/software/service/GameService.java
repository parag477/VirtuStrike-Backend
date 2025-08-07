package com.virtustrike.gaming.pvt.software.service;

import java.util.List;
import java.util.stream.Collectors;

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

    // ------------------- Add Game -------------------
    public GameResponseModel addGame(GameAddRequestModel gameAddRequestModel) {
        Game gameToAdd = gameModelToEntityConverter.addGame(gameAddRequestModel);
        Game savedGame = gameRepo.save(gameToAdd); // Persist to DB
        return gameEntityToModelConverter.findgame(savedGame);
    }

    // ------------------- Update Game -------------------
    public GameResponseModel updateGame(GameUpdateRequestModel gameUpdaterequestModel) throws Exception {
        Game updateGame = gameModelToEntityConverter.updateGame(gameUpdaterequestModel);
        Game savedGame = gameRepo.save(updateGame); // Persist changes
        return gameEntityToModelConverter.findgame(savedGame);
    }

    // ------------------- Find All Games (Admin) -------------------
    public List<GameResponseModel> findAllGames(Integer page, Integer size) {
        Page<Game> gamePage = gameRepo.findAll(PageRequest.of(page, size));
        return gameEntityToModelConverter.findAllGames(gamePage.getContent());
    }

    // ------------------- Find All Games (User - Exclude INACTIVE) -------------------
    public List<GameResponseModel> findAllGamesUser(Integer page, Integer size) {
        Page<Game> gamePage = gameRepo.findAll(PageRequest.of(page, size));
        List<Game> activeGames = gamePage.getContent().stream()
                .filter(game -> !GameStatus.INACTIVE.equals(game.getStatus()))
                .collect(Collectors.toList());
        return gameEntityToModelConverter.findAllGames(activeGames);
    }

    // ------------------- Update Game Status -------------------
    public GameResponseModel updateGameStatus(Integer id, GameStatus status) {
        Game game = gameRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found with ID: " + id));
        game.setStatus(status);
        Game updated = gameRepo.save(game);
        return gameEntityToModelConverter.findgame(updated);
    }

    // ------------------- Filter Games -------------------
    public List<GameResponseModel> filterGames(Integer centerId, String keyword, GameStatus status,
                                               Integer page, Integer size, String sortBy,
                                               Integer startdate, Integer enddate, String sortDir) {

        List<Game> filteredGames = gameCustomRepo.filterGames(centerId, keyword, status,
                page, size, startdate, enddate, sortBy, sortDir);

        return gameEntityToModelConverter.findAllGames(filteredGames);
    }

    // ------------------- Count All Games -------------------
    public long countAllGames() {
        return gameRepo.countAllGames();
    }

    // ------------------- Count Filtered Games -------------------
    public long countFilteredGames(Integer centerId, String keyword, GameStatus status,
                                   Integer startDate, Integer endDate) {
        return gameCustomRepo.countFilteredGames(centerId, keyword, status, startDate, endDate);
    }

    // ------------------- Get Game By ID -------------------
    public GameResponseModel getGameById(Integer id) {
        Game game = gameRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found with ID: " + id));
        return gameEntityToModelConverter.findgame(game);
    }
}