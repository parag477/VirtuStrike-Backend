package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import com.virtustrike.gaming.pvt.software.entity.Center;


@Repository
public interface CenterRepo  extends  JpaRepository<Center, Integer> {

	
	
	
	
}
