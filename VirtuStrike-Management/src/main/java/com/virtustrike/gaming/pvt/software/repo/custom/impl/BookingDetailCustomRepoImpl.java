//package com.virtustrike.gaming.pvt.software.repo.custom.impl;
//
//import java.time.LocalDate;
//import java.util.List;
//import org.springframework.stereotype.Component;
//
//import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
//import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
//import com.virtustrike.gaming.pvt.software.repo.custom.BookingDetailsCustomRepo;
//
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import jakarta.persistence.TypedQuery;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@Component
//public class BookingDetailCustomRepoImpl implements BookingDetailsCustomRepo {
//
//	@PersistenceContext
//	private EntityManager entityManager; // Added missing entity manager
//
//	@Override
//	public List<BookingDetail> filterBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus,
//			Integer page, Integer size, String sortBy) {
//		String query = createBookingQuery(paymentStatus, sortBy, slotDate);
//		log.debug("Generated Query: {}", query);
//
//		TypedQuery<BookingDetail> typedQuery = entityManager.createQuery(query, BookingDetail.class);
//		setBookingParams(typedQuery, slotDate, paymentStatus, page, size);
//
//		return typedQuery.getResultList();
//	}
//
//	private String createBookingQuery(PaymentStatus paymentStatus, String sortBy, LocalDate slotDate) {
//		// StringBuilder query = new StringBuilder("SELECT b FROM BookingDetail b"); //
//		// Corrected class name
//		StringBuilder query = new StringBuilder("SELECT b FROM BookingDetail b JOIN b.payment p");
//
//		boolean isWhereAdded = false;
//
//		if (slotDate != null) {
//			query.append(isWhereAdded ? " AND" : " WHERE");
//			query.append(" DATE(b.slotDate) = :slotDate");
//			isWhereAdded = true;
//		}
//
//		if (paymentStatus != null) {
//			query.append(isWhereAdded ? " AND " : " WHERE ");
//			isWhereAdded = true;
//			query.append(" p.paymentStatus = :paymentStatus ");
//		}
//
//       // if (paymentStatus != null) {
//       // query.append(isWhereAdded ? " AND " : " WHERE ");
//       // isWhereAdded = true;
//       // query.append(" b.paymentStatus = :paymentStatus ");
//       // }
//
//		// Sorting logic
//		if (sortBy != null && !sortBy.trim().isEmpty()) {
//			query.append(" ORDER BY b.").append(sortBy);
//		}
//
//		return query.toString();
//	}
//
//	private void setBookingParams(TypedQuery<BookingDetail> query, LocalDate slotDate, PaymentStatus paymentStatus,
//			Integer page, Integer size) {
//		if (paymentStatus != null) {
//			query.setParameter("paymentStatus", paymentStatus);
//		}
//
//		if (slotDate != null) {
//			query.setParameter("slotDate", java.sql.Date.valueOf(slotDate)); // convert to SQL Date
//		}
//		if (page != null && size != null) {
//			query.setFirstResult(page * size);
//			query.setMaxResults(size);
//		}
//	}
//	
//	@Override
//	public long countFilteredBookings(Integer centerId, LocalDate slotDate, PaymentStatus paymentStatus) {
//	    StringBuilder queryStr = new StringBuilder("SELECT COUNT(b) FROM BookingDetail b JOIN b.payment p");
//	    
//	    boolean isWhereAdded = false;
//
//	    if (centerId != null) {
//	        queryStr.append(isWhereAdded ? " AND" : " WHERE");
//	        queryStr.append(" b.center.id = :centerId");
//	        isWhereAdded = true;
//	    }
//
//	    if (slotDate != null) {
//	        queryStr.append(isWhereAdded ? " AND" : " WHERE");
//	        queryStr.append(" DATE(b.slotDate) = :slotDate");
//	        isWhereAdded = true;
//	    }
//
//	    if (paymentStatus != null) {
//	        queryStr.append(isWhereAdded ? " AND" : " WHERE");
//	        queryStr.append(" p.paymentStatus = :paymentStatus");
//	    }
//
//	    TypedQuery<Long> query = entityManager.createQuery(queryStr.toString(), Long.class);
//
//	    if (centerId != null) {
//	        query.setParameter("centerId", centerId);
//	    }
//
//	    if (slotDate != null) {
//	        query.setParameter("slotDate", java.sql.Date.valueOf(slotDate));
//	    }
//
//	    if (paymentStatus != null) {
//	        query.setParameter("paymentStatus", paymentStatus);
//	    }
//
//	    return query.getSingleResult();
//	}
//}