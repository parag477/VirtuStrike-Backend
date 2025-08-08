package com.virtustrike.gaming.pvt.software.service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.BookingDetailEntityToModel;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.Center;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.BookingSlot;
import com.virtustrike.gaming.pvt.software.model.request.AddBookingModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.BookingSlotRepo;
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import com.virtustrike.gaming.pvt.software.repo.custom.impl.BookingDetailCustomRepoImpl;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class BookingdetailSerive {

	// @Autowired
	// private BookingDetailCustomRepoImpl customRepo;

	@Autowired
	private BookingDetailEntityToModel bookingDetailEntityToModelConverter;

	@Autowired
	private BookingDetailRepo bookingDetailRepo;

	@Autowired
	private BookingSlotRepo bookingSlotRepo;

	@Autowired
	private SlotRepo slotRepo;

	@Autowired
	private CenterRepo centerRepo;

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private GameRepo gameRepo;
	@Autowired
	private BookingDetailCustomRepoImpl customRepo;

	// Add New Booking
	public BookingdetailResponseModel addBooking(AddBookingModelRequest request) throws Exception {
		if (request.getUserId() == null || request.getGameId() == null || request.getSlots() == null
				|| request.getSlots().isEmpty() || request.getSlotDate() == null) {
			throw new IllegalArgumentException("Required fields are missing.");
		}
		User user = userRepo.findById(request.getUserId()).orElseThrow(() -> new Exception("User not found"));
		Game game = gameRepo.findById(request.getGameId()).orElseThrow(() -> new Exception("Game not found"));
		Center center = centerRepo.findById(request.getCenterId()).orElseThrow(() -> new Exception("Center not found"));

		LocalDate slotLocalDate = request.getSlotDate();
		Timestamp slotDateTimestamp = Timestamp.valueOf(slotLocalDate.atStartOfDay());

		int playerCount = request.getPlayer();
		Integer minPlayer = game.getMinPlayers();
		Integer maxPlayer = game.getMaxPlayers();

		if (playerCount < minPlayer || playerCount > maxPlayer) {
			throw new Exception("Player count must be between " + minPlayer + " and " + maxPlayer);
		}

		// List of Booking Slot
		List<BookingSlot> bookingSlots = new ArrayList<>();
		double totalPrice = 0.0;

		for (Integer slotId : request.getSlots()) {
			Slot slot = slotRepo.findById(slotId).orElseThrow(() -> new Exception("Slot not found with ID: " + slotId));

			boolean alreadyBooked = bookingSlotRepo.existsBySlotAndSlotDate(slot, slotDateTimestamp);
			if (alreadyBooked) {
				throw new Exception("Slot " + slotId + " already booked.");
			}

			double priceForSlot = game.getPricePerHour().doubleValue() * playerCount;
			totalPrice += priceForSlot;

			BookingSlot bookingSlot = new BookingSlot();
			bookingSlot.setSlot(slot);
			bookingSlot.setSlotDate(slotDateTimestamp);
			bookingSlots.add(bookingSlot);
		}
		BookingDetail booking = new BookingDetail();
		booking.setUser(user);
		booking.setGame(game);
		booking.setCenter(center);
		booking.setPlayer(playerCount);
		booking.setTotalPrice(totalPrice);
		booking.setBookingStatus(BookingStatus.PENDING);
		booking.setBookingDate(new Timestamp(System.currentTimeMillis()));
		booking.setSlots(bookingSlots);

		for (BookingSlot bs : bookingSlots) {
			bs.setBooking(booking);
		}
		BookingDetail savedBooking = bookingDetailRepo.save(booking);
		
		// Map to your response model
		return bookingDetailEntityToModelConverter.convertBooking(savedBooking);
	}

	// All Booking
	public List<BookingdetailResponseModel> allBooking(Integer page, Integer size) {
		log.info("BookingDetailService: Fetching all bookings - page: {}, size: {}", page, size);

		Page<BookingDetail> bookingDetailsPage = bookingDetailRepo.findAll(PageRequest.of(page, size));

		return bookingDetailEntityToModelConverter.findAllBookings(bookingDetailsPage.getContent());
	}

	// Count All Booking Detail
	public long countAllbookingDetail() {
		return bookingDetailRepo.countAllBookings();
	}

	// Find By ID
	public BookingdetailResponseModel findById(Integer bookingId) {
		Optional<BookingDetail> optional = bookingDetailRepo.findById(bookingId);

		if (!optional.isPresent()) {
			return null;
		}
		return bookingDetailEntityToModelConverter.convertBooking(optional.get());
	}

	// Filter Bookings
	public List<BookingdetailResponseModel> filterBookings(Integer centerId, Integer gameId,
			BookingStatus bookingStatus, PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate,
			Date toBookingDate, String keyword, Integer page, Integer size, String sortBy) {
		log.info(
				"BookingDetailService: Filtering bookings with criteria: centerId={}, gameId={}, bookingStatus={}, paymentStatus={}, "
						+ "slotDate={}, fromBookingDate={}, toBookingDate={}, keyword={}, page={}, size={}, sortBy={}",
				centerId, gameId, bookingStatus, paymentStatus, slotDate, fromBookingDate, toBookingDate, keyword, page,
				size, sortBy);
		List<BookingDetail> bookingDetails = customRepo.filterBookings(centerId, gameId, bookingStatus, paymentStatus,
				slotDate, fromBookingDate, toBookingDate, keyword, page, size, sortBy);
		return bookingDetailEntityToModelConverter.findAllBookings(bookingDetails);
	}

	// Count Filtered Bookings
	public long countFilteredBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword) {

		return customRepo.countFilteredBookings(centerId, gameId, bookingStatus, paymentStatus, slotDate,
				fromBookingDate, toBookingDate, keyword);
	}
}