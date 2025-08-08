package com.virtustrike.gaming.pvt.software.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;

@Repository
public interface BookingDetailRepo extends JpaRepository<BookingDetail, Integer> {

	@Query("SELECT COUNT(b) FROM BookingDetail b")
	long countAllBookings();

	// Optional<BookingDetail> findBySlotAndSlotDateAndStatusNot(Slot slot, Date
	// slotDate, BookingDetail.BookingStatus bookingStatus );

	// Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot,
	// Date slotDate, BookingStatus bookingStatus);

	// Optional<BookingDetail> findBySlotAndSlotDateAndBookingStatusNot(Slot slot,
	// Date slotDate, BookingDetail.BookingStatus bookingStatus);

	@Query("SELECT SUM(bd.totalPrice) FROM BookingDetail bd WHERE DATE(bd.bookingDate) = CURRENT_DATE")
	Double getTodayRevenue();

	@Query("SELECT SUM(bd.totalPrice) FROM BookingDetail bd WHERE bd.bookingDate >= :startDate")
	Double getRevenueSince(@Param("startDate") LocalDateTime startDate);

	@Query("SELECT g.name, COUNT(bd), SUM(bd.totalPrice) " + "FROM BookingDetail bd JOIN bd.game g "
			+ "GROUP BY g.name ORDER BY COUNT(bd) DESC")
	List<Object[]> getMostPlayedGamesChartData();

	@Query("SELECT COUNT(DISTINCT b.user.id) FROM BookingDetail b")
	int countPlayedUsers();

	@Query("SELECT DATE(b.bookingDate), COUNT(b) " + "FROM BookingDetail b " + "WHERE b.bookingDate >= :startDate "
			+ "GROUP BY DATE(b.bookingDate) " + "ORDER BY DATE(b.bookingDate)")
	List<Object[]> getBookingCountByDate(@Param("startDate") LocalDateTime startDate);

	@Query(value = """
			    SELECT g.name AS game_name, s.slot_time, COUNT(*) AS total_bookings
			    FROM booking_detail bd
			    JOIN game g ON bd.game_id = g.id
			    JOIN booking_slot bs ON bs.booking_id = bd.id
			    JOIN slot s ON bs.slot_id = s.id
			    GROUP BY g.name, s.slot_time
			    ORDER BY g.name, s.slot_time
			""", nativeQuery = true)
	List<Object[]> getGameSlotHeatmapData();

	@Query(value = "SELECT COUNT(DISTINCT user_id) FROM booking_detail WHERE DATE(booking_date) = CURDATE()", nativeQuery = true)
	int countPlayedToday();

	@Query(value = "SELECT COUNT(DISTINCT user_id) FROM booking_detail WHERE booking_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)", nativeQuery = true)
	int countPlayedThisWeek();

	@Query(value = "SELECT COUNT(DISTINCT user_id) FROM booking_detail WHERE MONTH(booking_date) = MONTH(CURDATE()) AND YEAR(booking_date) = YEAR(CURDATE())", nativeQuery = true)
	int countPlayedThisMonth();

	@Query(value = "SELECT COUNT(DISTINCT user_id) FROM booking_detail WHERE YEAR(booking_date) = YEAR(CURDATE())", nativeQuery = true)
	int countPlayedThisYear();

	@Query("""
			    SELECT u.fullName, u.mobileNumber, COUNT(bd.id) AS bookingCount
			    FROM BookingDetail bd
			    JOIN bd.user u
			    WHERE bd.bookingDate BETWEEN :startDate AND :endDate
			    GROUP BY u.id, u.fullName, u.mobileNumber
			    HAVING COUNT(bd.id) >= :minCount
			    ORDER BY bookingCount DESC
			""")
	List<Object[]> findUserBookingCountInRange(@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate, @Param("minCount") Long minCount);
}