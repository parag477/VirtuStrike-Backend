package com.virtustrike.gaming.pvt.software.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.User;

import jakarta.transaction.Transactional;

@Repository
public interface UserRepo extends JpaRepository<User, Integer> {

	// Login or account check using email
	@Query("select e from User e where e.email=:email")
	User findByEmailUser(@Param("email") String email);

	// Login or account check using mobile number
	@Query("select e from User e where e.mobileNumber=:mobileNumber")
	User findByMobileNumberUser(@Param("mobileNumber") String mobileNumber);

	// Checks if a user already exists with the given email or mobile number.
	// Returns true if a match is found; otherwise, false.
	boolean existsByEmailOrMobileNumber(String email, String mobileNumber);

	// Find user by mobile number (used in login)
	Optional<User> findByMobileNumber(String mobileNumber);

	// Used for checking if email/mobile already exists (signup validation)
	Optional<User> findByEmailOrMobileNumber(String email, String mobileNumber);

	// Used in forgot password to update password using email or mobile number
	@Modifying
	@Transactional
	@Query("UPDATE User e SET e.password = :password WHERE e.mobileNumber = :userName OR e.email = :userName")
	int forgotPassword(@Param("userName") String userName, @Param("password") String password);

	// [Optional use] Old login query using raw password - not recommended with
	// encrypted passwords
	@Query("SELECT u FROM User u WHERE u.mobileNumber = :mobile AND u.password = :password AND u.isDeleted = 0")
	User findByLogin(@Param("mobile") String mobile, @Param("password") String password);

	// Used in login to make sure user is not soft-deleted
	User findByMobileNumberAndIsDeleted(String mobile, int isDeleted);

	// Used in dash-board analytics to count users registered today
	@Query("SELECT COUNT(u) FROM User u WHERE DATE(u.createdAt) = CURRENT_DATE")
	long countUsersRegisteredToday();

	// Counts all users regardless of deleted status (used in admin panel)
	@Query("SELECT COUNT(u) FROM User u")
	long countAllUsers();

	// Used in pagination with filters – fetch users registered after specific date-time
	List<User> findByCreatedAtAfter(LocalDateTime dateTime, Pageable pageable);

	// Used in charts/analytics to count users after a specific date
	long countByCreatedAtAfter(LocalDateTime dateTime);

	// Counts total active (non-deleted) users – useful for dash-board
	@Query("SELECT COUNT(u) FROM User u WHERE u.isDeleted = 0")
	int countTotalUsers();

	@Query(value = "SELECT COUNT(*) FROM user WHERE DATE(created_at) = CURDATE()", nativeQuery = true)
	int countLoggedInToday();

	@Query(value = "SELECT COUNT(*) FROM user WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)", nativeQuery = true)
	int countLoggedInThisWeek();

	@Query(value = "SELECT COUNT(*) FROM user WHERE MONTH(created_at) = MONTH(CURDATE()) AND YEAR(created_at) = YEAR(CURDATE())", nativeQuery = true)
	int countLoggedInThisMonth();

	@Query(value = "SELECT COUNT(*) FROM user WHERE YEAR(created_at) = YEAR(CURDATE())", nativeQuery = true)
	int countLoggedInThisYear();
	
	@Query("SELECT u FROM User u " +
	           "JOIN com.virtustrike.gaming.pvt.software.entity.UserRole ur ON u.id = ur.user.id AND ur.isDeleted = 0 " +
	           "JOIN com.virtustrike.gaming.pvt.software.entity.Role r ON ur.role.id = r.id " +
	           "WHERE r.name = 'User' AND u.isDeleted = 0 " +
	           "ORDER BY u.createdAt DESC")
	    Page<User> findUsersByUserRole(Pageable pageable);

	    @Query("SELECT COUNT(u) FROM User u " +
	           "JOIN com.virtustrike.gaming.pvt.software.entity.UserRole ur ON u.id = ur.user.id AND ur.isDeleted = 0 " +
	           "JOIN com.virtustrike.gaming.pvt.software.entity.Role r ON ur.role.id = r.id " +
	           "WHERE r.name = 'User' AND u.isDeleted = 0")
	    long countUsersByUserRole();

	User findByEmail(String email);
}