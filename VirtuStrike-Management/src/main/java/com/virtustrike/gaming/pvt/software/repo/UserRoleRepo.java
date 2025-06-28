package com.virtustrike.gaming.pvt.software.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.UserRole;

@Repository
public interface UserRoleRepo extends JpaRepository<UserRole, Integer> {

	Optional<UserRole> findByUserIdAndIsDeleted(int userId, int isDeleted);
}