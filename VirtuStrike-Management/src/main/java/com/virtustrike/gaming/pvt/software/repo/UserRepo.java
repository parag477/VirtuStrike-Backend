package com.virtustrike.gaming.pvt.software.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.User;

import jakarta.transaction.Transactional;

@Repository
public interface UserRepo extends JpaRepository<com.virtustrike.gaming.pvt.software.entity.User, Integer> {

	@Query("select e from User e where e.email=:email")
	User findByEmailUser(@Param("email") String email);

	@Query("select e from User e where e.mobileNumber=:mobileNumber")
	User findByMobileNumberUser(@Param("mobileNumber") String mobileNumber);

	Optional<User> findByEmailOrMobileNumber(String email, String mobileNumber);

	@Modifying
	@Transactional
	@Query("UPDATE User e SET e.password = :password WHERE e.mobileNumber = :userName OR e.email = :userName")
	int forgotPassword(@Param("userName") String userName, @Param("password") String password);

	// @Query("SELECT e FROM User e WHERE (e.mobileNumber = :userName OR e.email =
	// :userName) AND e.password = :password")
	// User findByLogin(@Param("userName") String userName, @Param("password")
	// String password);

	@Query("SELECT u FROM User u WHERE u.mobileNumber = :mobile AND u.password = :password AND u.isDeleted = 0")
	User findByLogin(@Param("mobile") String mobile, @Param("password") String password);

	User findByMobileNumberAndIsDeleted(String mobile, int isDeleted);

	@Query("SELECT COUNT(u) FROM User u WHERE DATE(u.createdAt) = CURRENT_DATE")
	long countUsersRegisteredToday();

	// Correct count all users query
	@Query("SELECT COUNT(u) FROM User u")
	long countAllUsers();

	List<User> findByCreatedAtAfter(LocalDateTime dateTime, Pageable pageable);

	long countByCreatedAtAfter(LocalDateTime dateTime);
}