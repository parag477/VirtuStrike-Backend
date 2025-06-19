package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.Admin;


@Repository
public interface AdminRepo extends JpaRepository<Admin, Integer> {
	
	@Query("select e from Admin e where e.email=:email")
	Admin findbyemail(@Param("email") String email);
}