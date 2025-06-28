package com.virtustrike.gaming.pvt.software.service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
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
import com.virtustrike.gaming.pvt.software.entity.Slot;
import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.model.request.AddBokingModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.BookingdetailResponseModel;
import com.virtustrike.gaming.pvt.software.model.response.SlotInfo;
import com.virtustrike.gaming.pvt.software.repo.BookingDetailRepo;
import com.virtustrike.gaming.pvt.software.repo.CenterRepo;
import com.virtustrike.gaming.pvt.software.repo.GameRepo;
import com.virtustrike.gaming.pvt.software.repo.SlotRepo;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class BookingdetailSerive {


//    @Autowired
//    private BookingDetailCustomRepoImpl customRepo;

    @Autowired
    private BookingDetailEntityToModel bookingDetailEntityToModelConverter;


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

 // Booking service method
    
    public BookingdetailResponseModel addBooking(AddBokingModelRequest request) throws Exception {
        if (request.getUserId() == null || request.getGameId() == null ||
            request.getSlots() == null || request.getSlots().isEmpty() || request.getSlotDate() == null) {
            throw new IllegalArgumentException("User ID, Game ID, Slots, and Slot Date are required");
        }

        User user = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new Exception("User not found with ID: " + request.getUserId()));
        Game game = gameRepo.findById(request.getGameId())
                .orElseThrow(() -> new Exception("Game not found with ID: " + request.getGameId()));
        Center center = centerRepo.findById(request.getCenterId())
 
        		.orElseThrow(() -> new Exception("Center not found with ID: " + request.getCenterId()));

        int players = request.getPlayer();
        if (players <= 0 || players > game.getMaxPlayers()) {
            throw new Exception("Players should be between 1 and " + game.getMaxPlayers());
        }

        Timestamp slotDateTimestamp = Timestamp.valueOf(request.getSlotDate().atStartOfDay());

        List<SlotInfo> slotInfos = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        BookingDetail lastSavedBooking = null;

        for (Integer slotId : request.getSlots()) {
            Slot slot = slotRepo.findById(slotId)
                    .orElseThrow(() -> new Exception("Slot not found with ID: " + slotId));

            Optional<BookingDetail> existingBooking = bookingDetailRepo
                    .findBySlotAndSlotDateAndBookingStatusNot(slot, slotDateTimestamp, BookingStatus.COMPLETED);

            if (existingBooking.isPresent()) {
                throw new Exception("Slot " + slot.getId() + " is already booked.");
            }

            BigDecimal thisSlotPrice = game.getPricePerHour().multiply(BigDecimal.valueOf(players));
            totalPrice = totalPrice.add(thisSlotPrice);

            BookingDetail booking = new BookingDetail();
            booking.setUser(user);
            booking.setGame(game);
            booking.setCenter(center);
            booking.setSlot(slot);
            booking.setSlotDate(slotDateTimestamp);
            booking.setBookingDate(new Timestamp(System.currentTimeMillis()));
            booking.setBookingStatus(BookingStatus.PENDING);
            booking.setTotalPrice(thisSlotPrice);
            booking.setPlayer(players);

            lastSavedBooking = bookingDetailRepo.save(booking);
            slotInfos.add(new SlotInfo(slot.getSlotTime(), slotDateTimestamp));
        }

        BookingdetailResponseModel response = bookingDetailEntityToModelConverter.convertBooking(lastSavedBooking);
        response.setSlots(slotInfos); // override slot list
        response.setTotalPrice(totalPrice.doubleValue()); // total across all slots

        return response;
    }


//    public List<BookingdetailResponseModel> addBooking(AddBokingModelRequest request) throws Exception {
//        // Validate input
//        if (request.getUserId() == null || request.getGameId() == null ||
//            request.getSlots() == null || request.getSlots().isEmpty() || request.getSlotDate() == null) {
//            throw new IllegalArgumentException("User ID, Game ID, Slots, and Slot Date are required");
//        }
//
//        // Fetch main entities
//        User user = userRepo.findById(request.getUserId())
//                .orElseThrow(() -> new Exception("User not found with ID: " + request.getUserId()));
//
//        Game game = gameRepo.findById(request.getGameId())
//                .orElseThrow(() -> new Exception("Game not found with ID: " + request.getGameId()));
//
//        Center center = centerRepo.findById(request.getCenterId())
//                .orElseThrow(() -> new Exception("Center not found with ID: " + request.getCenterId()));
//
//        int players = request.getPlayer();
//        if (players <=0 || players > game.getMaxPlayers()) {
//            throw new Exception("Players should be between 1 and " + game.getMaxPlayers());
//        }
//
//        // Convert slot date
//        Timestamp slotDateTimestamp = Timestamp.valueOf(request.getSlotDate().atStartOfDay());
//
//        // Final response list
//        List<BookingdetailResponseModel> responses = new ArrayList<>();
//
//        for (Integer slotId : request.getSlots()) {
//            Slot slot = slotRepo.findById(slotId)
//                    .orElseThrow(() -> new Exception("Slot not found with ID: " + slotId));
//
//            Optional<BookingDetail> existingBooking = bookingDetailRepo
//                    .findBySlotAndSlotDateAndBookingStatusNot(slot, slotDateTimestamp, BookingStatus.COMPLETED);
//            
//            
//            if (existingBooking.isPresent()) {
//                throw new Exception("Slot " + slot.getId() + " is already booked.");
//            }
//
//            BigDecimal totalPrice = game.getPricePerHour().multiply(BigDecimal.valueOf(players));
//
//            BookingDetail booking = new BookingDetail();
//            booking.setUser(user);
//            booking.setGame(game);
//            booking.setCenter(center);
//            booking.setSlot(slot);
//            booking.setSlotDate(slotDateTimestamp);
//            booking.setBookingDate(new Timestamp(System.currentTimeMillis()));
//            booking.setBookingStatus(BookingStatus.PENDING);
//            booking.setTotalPrice(totalPrice);
//            booking.setPlayer(players);
//
//            BookingDetail saved = bookingDetailRepo.save(booking);
//            responses.add(bookingDetailEntityToModelConverter.convertBooking(saved));
//        }
//
//        return responses;
//    }
    
//    public List<BookingdetailResponseModel> filterBookings(
//            Integer centerId,
//            LocalDate slotDate,
//            PaymentStatus paymentStatus,
//            Integer page,
//            Integer size,
//            String sortBy) throws Exception {
//
//        log.info("BookingDetailService: Filtering bookings with centerId={}, slotDate={}, paymentStatus={}, page={}, size={}, sortBy={}",
//                centerId, slotDate, paymentStatus, page, size, sortBy);
//
//        List<BookingDetail> bookingDetails = customRepo.filterBookings(centerId, slotDate, paymentStatus, page, size, sortBy);
//
//        return bookingDetailEntityToModelConverter.findAllBookings(bookingDetails);
//    }
//
//    
//    public List<BookingdetailResponseModel> allBooking(Integer page, Integer size) {
//        log.info("BookingDetailService: Fetching all bookings - page: {}, size: {}", page, size);
//
//        Page<BookingDetail> bookingDetailsPage = bookingDetailRepo.findAll(PageRequest.of(page, size));
//
//        return bookingDetailEntityToModelConverter.findAllBookings(bookingDetailsPage.getContent());
//    }
//
//
//	public long countAllbookingDetail() {
//		
//		return bookingDetailRepo.countAllBookings();
//	}
//	
//	public long countFilteredBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus) {
//	    return customRepo.countFilteredBookings(centerId, slotDate, paymentStatus);
//	}
//
//
////	public BookingdetailResponseModel findById(Integer bookingId) {
////		BookingDetail bookingDetail = bookingDetailRepo.;
////		return bookingDetailEntityToModelConverter.convertBooking(bookingDetail);
////	}
//	
//	public BookingdetailResponseModel findById(Integer bookingId) {
//	    Optional<BookingDetail> optional = bookingDetailRepo.findById(bookingId);
//
//	    if (!optional.isPresent()) {
//	        return null;
//	    }
//
//	    return bookingDetailEntityToModelConverter.convertBooking(optional.get());
//	}
}