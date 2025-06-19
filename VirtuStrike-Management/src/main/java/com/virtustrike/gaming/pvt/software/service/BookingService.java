package com.virtustrike.gaming.pvt.software.service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.converter.model.BookingDetailEntityToModel;
import com.virtustrike.gaming.pvt.software.entity.Boking;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.Center;
import com.virtustrike.gaming.pvt.software.entity.Game;
import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.model.request.AddBokingModelRequest;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;
import com.virtustrike.gaming.pvt.software.repo.BokingRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Page;

import java.util.stream.Collectors;
import com.virtustrike.gaming.pvt.software.model.response.BokingResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;

@Service
public class BookingService {
	@Autowired
	private BookingDetailRepo bookingDetailRepo;
	@Autowired
	private SlotRepo slotRepo;
	@Autowired
	private CenterRepo centerRepo;
	@Autowired
	private UserRepo userRepo;
	@Autowired
	private GameRepo gameRepo;
	@Autowired
	private BookingDetailEntityToModel bookingDetailEntityToModelConverter;

	public BookingdetailResponseModel addBooking(AddBokingModelRequest request) throws Exception {
		if (request.getUserId() == null || request.getGameId() == null || request.getSlot() == null
				|| request.getSlotDate() == null) {
			throw new IllegalArgumentException("User ID, Game ID, Slot ID, and Slot Date are required");
		}

		User user = userRepo.findById(request.getUserId())
				.orElseThrow(() -> new Exception("User not found with ID: " + request.getUserId()));
		Game game = gameRepo.findById(request.getGameId())
				.orElseThrow(() -> new Exception("Game not found with ID: " + request.getGameId()));
		Slot slot = slotRepo.findById(request.getSlot())
				.orElseThrow(() -> new Exception("Slot not found with ID: " + request.getSlot()));
		Center center = centerRepo.findById(request.getCenterId())
				.orElseThrow(() -> new Exception("Center not found with ID: " + request.getCenterId()));

		Timestamp slotDateTimestamp = Timestamp.valueOf(request.getSlotDate().atStartOfDay());

		Optional<BookingDetail> existingBooking = bookingDetailRepo.findBySlotAndSlotDateAndStatusNot(slot,
				slotDateTimestamp, BookingStatus.COMPLETED);

		if (existingBooking.isPresent()) {
			throw new Exception("This slot is already booked.");
		}

		int players = request.getPlayer();
		if (players <= 0 || players > game.getMaxPlayers()) {
			throw new Exception("Players should be between 1 and " + game.getMaxPlayers());
		}

		BigDecimal totalPrice = game.getPricePerHour().multiply(BigDecimal.valueOf(players));

		BookingDetail booking = new BookingDetail();
		booking.setUser(user);
		booking.setGame(game);
		booking.setCenter(center);
		booking.setSlot(slot);
		booking.setSlotDate(slotDateTimestamp);
		booking.setBookingDate(new Timestamp(System.currentTimeMillis()));
		booking.setStatus(BookingStatus.PENDING);
		booking.setTotalPrice(totalPrice);
		booking.setPlayer(players);

		BookingDetail data = bookingDetailRepo.save(booking);
		System.out.println("Booking created successfully.");
		return bookingDetailEntityToModelConverter.bookingconformation(data);
	}

//    public void addBooking(AddBokingModelRequest request) throws Exception {
//  //`       ✅ Check if user exists
//    	  if (request.getUserId() == null) {
//    	        throw new IllegalArgumentException("User ID is required");
//    	    }
//
//    	    if (request.getGameId() == null) {
//    	        throw new IllegalArgumentException("Game ID is required");
//    	    }
//
//    	    User user = userRepo.findById(request.getUserId())
//    	        .orElseThrow(() -> new Exception("User not found with ID: " + request.getUserId()));
//    	    Game game = gameRepo.findById(request.getGameId())
//    	        .orElseThrow(() -> new Exception("Game not found with ID: " + request.getGameId()));
//    	    
//        // ✅ Create and populate booking
//        BookingDetail booking = new BookingDetail();
//        booking.setUserId(request.getUserId());
//        booking.setGame(game); // Set Game entity
//
//        // ✅ Convert LocalDateTime to java.util.Date
//        LocalDateTime localDateTime = request.getDateTime(); 
//        Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
//        booking.setDateTime(date);
//
//        booking.setPlayers(request.getPlayers());
//        booking.setTotalPrice(request.getPrice());
//        booking.setAddresesId(request.getAddresesId());
//
//        // ✅ Save
//        BokingDetail savedBooking = bookingDetailRepo.save(booking);
//        System.out.println("BookingDetails ID saved: " + savedBooking.getId());
//    }
//    
//    
//    
//  
//    public List<BokingResponseModel> getAllBookings(Integer page, Integer size) {
//        int pageNumber = (page != null && page >= 0) ? page : 0;
//        int pageSize = (size != null && size > 0) ? size : 10; // Default to 10 if invalid
//
//        Pageable pageable = PageRequest.of(pageNumber, pageSize);
//        Page<BokingDetail> bookingPage = bookingDetailRepo.findAll(pageable);
//
//        return bookingPage.stream().map(booking -> {
//            BokingResponseModel response = new BokingResponseModel();
//
//            User user = userRepo.findById(booking.getUserId()).orElse(null);
//            response.setFullName(user != null ? user.getFullName() : "N/A");
//            response.setEmail(user != null ? user.getEmail() : "N/A");
//            response.setMobileNumber(user != null ? user.getMobileNumber() : "N/A");
//
//            response.setDateTime(booking.getDateTime().toInstant()
//                .atZone(ZoneId.systemDefault())
//                .toLocalDateTime());
//
//            response.setPrice(booking.getPrice());
//            response.setPlayers(booking.getPlayers());
//            response.setPaymentStatus("Paid");  // Hardcoded for now
//            response.setBranchLocation("Main Branch"); // Hardcoded for now
//
//            return response;
//        }).collect(Collectors.toList());
//    }
}