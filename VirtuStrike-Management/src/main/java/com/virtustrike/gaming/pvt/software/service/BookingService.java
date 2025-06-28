//package com.virtustrike.gaming.pvt.software.service;
//
//import java.math.BigDecimal;
//import java.sql.Timestamp;
//import java.time.LocalDate;
//import java.util.Optional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.virtustrike.gaming.pvt.software.converter.model.BookingDetailEntityToModel;
//import com.virtustrike.gaming.pvt.software.entity.*;
//import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
//import com.virtustrike.gaming.pvt.software.model.request.AddBokingModelRequest;
//import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
//import com.virtustrike.gaming.pvt.software.repo.*;
//
//@Service
//public class BookingService {
//
//    @Autowired
//    private BookingDetailRepo bookingDetailRepo;
//
//    @Autowired
//    private SlotRepo slotRepo;
//
//    @Autowired
//    private CenterRepo centerRepo;
//
//    @Autowired
//    private UserRepo userRepo;
//
//    @Autowired
//    private GameRepo gameRepo;
//
//    @Autowired
//    private BookingDetailEntityToModel bookingDetailEntityToModelConverter;
//
//    public BookingdetailResponseModel addBooking(AddBokingModelRequest request) throws Exception {
//        // Validate required fields
//        if (request.getUserId() == null || request.getGameId() == null ||
//            request.getSlot() == null || request.getSlotDate() == null) {
//            throw new IllegalArgumentException("User ID, Game ID, Slot ID, and Slot Date are required");
//        }
//
//        // Fetch entities
//        User user = userRepo.findById(request.getUserId())
//                .orElseThrow(() -> new Exception("User not found with ID: " + request.getUserId()));
//
//        Game game = gameRepo.findById(request.getGameId())
//                .orElseThrow(() -> new Exception("Game not found with ID: " + request.getGameId()));
//
//        Slot slot = slotRepo.findById(request.getSlot())
//                .orElseThrow(() -> new Exception("Slot not found with ID: " + request.getSlot()));
//
//        Center center = centerRepo.findById(request.getCenterId())
//                .orElseThrow(() -> new Exception("Center not found with ID: " + request.getCenterId()));
//
//        // Convert LocalDate to Timestamp (at start of day)
//        Timestamp slotDateTimestamp = Timestamp.valueOf(request.getSlotDate().atStartOfDay());
//
//        // Check for existing booking (exclude COMPLETED status)
//        Optional<BookingDetail> existingBooking = bookingDetailRepo
//                .findBySlotAndSlotDateAndStatusNot(slot, slotDateTimestamp, BookingStatus.COMPLETED);
//
//        if (existingBooking.isPresent()) {
//            throw new Exception("This slot is already booked.");
//        }
//
//        // Validate player count
//        int players = request.getPlayer();
//        if (players <= 0 || players > game.getMaxPlayers()) {
//            throw new Exception("Players should be between 1 and " + game.getMaxPlayers());
//        }
//
//        // Calculate price
//        BigDecimal totalPrice = game.getPricePerHour().multiply(BigDecimal.valueOf(players));
//
//        // Build booking entity
//        BookingDetail booking = new BookingDetail();
//        booking.setUser(user);
//        booking.setGame(game);
//        booking.setCenter(center);
//        booking.setSlot(slot);
//        booking.setSlotDate(slotDateTimestamp);
//        booking.setBookingDate(new Timestamp(System.currentTimeMillis()));
//        booking.setStatus(BookingStatus.PENDING);
//        booking.setTotalPrice(totalPrice);
//        booking.setPlayer(players);
//
//        // Save booking
//        BookingDetail savedBooking = bookingDetailRepo.save(booking);
//
//        // Convert to response model
//        return bookingDetailEntityToModelConverter.bookingconformation(savedBooking);
//    }
//}
