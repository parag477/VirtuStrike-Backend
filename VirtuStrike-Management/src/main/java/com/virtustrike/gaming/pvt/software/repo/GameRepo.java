package com.virtustrike.gaming.pvt.software.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.virtustrike.gaming.pvt.software.entity.Game;

@Repository
public interface GameRepo extends JpaRepository<Game, Integer> {

	List<Game> findByNameAndCenterId(String name, int centerId);

	@Query("SELECT COUNT(g) FROM Game g")
	long countAllGames();

	
	@Query("SELECT COUNT(e) FROM Game e where e.maxPlayers =:label")
	Integer countByMaxPlayers(@Param("label") Integer label);
}