package com.virtustrike.gaming.pvt.software.repo.custom;

import java.util.List;

import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;

public interface GameCustomRepo {
	
	List<Game> filterGames(Integer centerId, String keyword, GameStatus status, Integer page, Integer size,
			Integer startdate, Integer enddate, String sortBy, String sortDir);

	long countFilteredGames(Integer centerId, String keyword, GameStatus status, Integer startDate, Integer endDate);
}