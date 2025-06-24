package com.virtustrike.gaming.pvt.software.repo.custom.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Game.GameStatus;
import com.virtustrike.gaming.pvt.software.repo.custom.GameCustomRepo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@Repository
public class GameCustomRepoImpl implements GameCustomRepo {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<Game> filterGames(Integer centerId, String keyword, GameStatus status, Integer page, Integer size,
	                              Integer startDate, Integer endDate, String sortBy, String sortDir) {
	    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
	    CriteriaQuery<Game> cq = cb.createQuery(Game.class);
	    Root<Game> root = cq.from(Game.class);

	    List<Predicate> predicates = new ArrayList<>();

	    if (centerId != null) {
	        predicates.add(cb.equal(root.get("center").get("id"), centerId));
	    }

	    if (keyword != null && !keyword.trim().isEmpty()) {
	        Predicate nameLike = cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%");
	        Predicate descLike = cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%");
	        predicates.add(cb.or(nameLike, descLike));
	    }

	    if (status != null) {
	        predicates.add(cb.equal(root.get("status"), status));
	    }

	    if (startDate != null) {
	        predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), java.sql.Date.valueOf(LocalDate.ofEpochDay(startDate))));
	    }

	    if (endDate != null) {
	        predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), java.sql.Date.valueOf(LocalDate.ofEpochDay(endDate))));
	    }

	    cq.where(predicates.toArray(new Predicate[0])) ;

	    // Sorting
	    try {
	        if ("desc".equalsIgnoreCase(sortDir)) {
	            cq.orderBy(cb.desc(root.get(sortBy)));
	        } else {
	            cq.orderBy(cb.asc(root.get(sortBy)));
	        }
	    } catch (IllegalArgumentException ex) {
	        log.warn("Invalid sortBy field: {}", sortBy);
	    }

	    TypedQuery<Game> query = entityManager.createQuery(cq);
	    query.setFirstResult(Math.max(0, page) * size);
	    query.setMaxResults(size);

	    return query.getResultList();
	}

	@Override
	public long countFilteredGames(Integer centerId, String keyword, GameStatus status, Integer startDate, Integer endDate) {
	    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
	    CriteriaQuery<Long> cq = cb.createQuery(Long.class);
	    Root<Game> root = cq.from(Game.class);

	    List<Predicate> predicates = new ArrayList<>();

	    if (centerId != null) {
	        predicates.add(cb.equal(root.get("center").get("id"), centerId));
	    }

	    if (keyword != null && !keyword.trim().isEmpty()) {
	        Predicate nameLike = cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%");
	        Predicate descLike = cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%");
	        predicates.add(cb.or(nameLike, descLike));
	    }

	    if (status != null) {
	        predicates.add(cb.equal(root.get("status"), status));
	    }

	    if (startDate != null) {
	        predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), java.sql.Date.valueOf(LocalDate.ofEpochDay(startDate))));
	    }

	    if (endDate != null) {
	        predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), java.sql.Date.valueOf(LocalDate.ofEpochDay(endDate))));
	    }

	    cq.select(cb.count(root)).where(predicates.toArray(new Predicate[0]));

	    return entityManager.createQuery(cq).getSingleResult();
	}

	  
	
}