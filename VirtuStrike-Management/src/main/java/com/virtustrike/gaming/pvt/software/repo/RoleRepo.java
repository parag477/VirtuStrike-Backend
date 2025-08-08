package com.virtustrike.gaming.pvt.software.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.Role;

@Repository
public interface RoleRepo extends JpaRepository<Role, Integer> {
	
	Role findByName(String name);
}