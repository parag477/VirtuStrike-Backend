package com.virtustrike.gaming.pvt.software.repo.custom.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Component;

import com.virtustrike.gaming.pvt.software.entity.BookingDetail;
import com.virtustrike.gaming.pvt.software.entity.BookingDetail.BookingStatus;
import com.virtustrike.gaming.pvt.software.entity.BookingSlot;
import com.virtustrike.gaming.pvt.software.entity.Payment.PaymentStatus;
import com.virtustrike.gaming.pvt.software.repo.custom.BookingDetailsCustomRepo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class BookingDetailCustomRepoImpl implements BookingDetailsCustomRepo {

	@PersistenceContext
	private EntityManager entityManager;

	// Filter Booking
	@Override
	public List<BookingDetail> filterBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword,
			Integer page, Integer size, String sortBy) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<BookingDetail> cq = cb.createQuery(BookingDetail.class);
		Root<BookingDetail> root = cq.from(BookingDetail.class);

		// Create joins
		Join<Object, Object> userJoin = root.join("user", JoinType.LEFT);
		Join<Object, Object> gameJoin = root.join("game", JoinType.LEFT);
		Join<Object, Object> centerJoin = root.join("center", JoinType.LEFT);
		Join<Object, Object> paymentJoin = root.join("payment", JoinType.LEFT);

		List<Predicate> predicates = buildPredicates(cb, root, userJoin, gameJoin, centerJoin, paymentJoin, centerId,
				gameId, bookingStatus, paymentStatus, slotDate, fromBookingDate, toBookingDate, keyword);

		cq.where(predicates.toArray(new Predicate[0]));

		// Safe sort
		List<String> allowedSorts = List.of("bookingDate", "totalPrice", "id");
		if (sortBy != null && allowedSorts.contains(sortBy)) {
			cq.orderBy(cb.asc(root.get(sortBy)));
		}

		TypedQuery<BookingDetail> query = entityManager.createQuery(cq);
		int safePage = (page == null || page < 0) ? 0 : page;
		int safeSize = (size == null || size <= 0) ? 10 : size;
		query.setFirstResult(safePage * safeSize);
		query.setMaxResults(safeSize);

		return query.getResultList();
	}

	// Count Filter Booking
	@Override
	public long countFilteredBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus, LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword) {

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> cq = cb.createQuery(Long.class);
		Root<BookingDetail> root = cq.from(BookingDetail.class);

		Join<Object, Object> userJoin = root.join("user", JoinType.LEFT);
		Join<Object, Object> gameJoin = root.join("game", JoinType.LEFT);
		Join<Object, Object> centerJoin = root.join("center", JoinType.LEFT);
		Join<Object, Object> paymentJoin = root.join("payment", JoinType.LEFT);

		cq.select(cb.count(root));

		List<Predicate> predicates = buildPredicates(cb, root, userJoin, gameJoin, centerJoin, paymentJoin, centerId,
				gameId, bookingStatus, paymentStatus, slotDate, fromBookingDate, toBookingDate, keyword);

		cq.where(predicates.toArray(new Predicate[0]));
		return entityManager.createQuery(cq).getSingleResult();
	}

	// Build Predicates
	private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<BookingDetail> root, Join<Object, Object> userJoin,
			Join<Object, Object> gameJoin, Join<Object, Object> centerJoin, Join<Object, Object> paymentJoin,
			Integer centerId, Integer gameId, BookingStatus bookingStatus, PaymentStatus paymentStatus,
			LocalDate slotDate, Date fromBookingDate, Date toBookingDate, String keyword) {

		List<Predicate> predicates = new ArrayList<>();

		if (centerId != null) {
			predicates.add(cb.equal(centerJoin.get("id"), centerId));
		}
		if (gameId != null) {
			predicates.add(cb.equal(gameJoin.get("id"), gameId));
		}
		if (bookingStatus != null) {
			predicates.add(cb.equal(root.get("bookingStatus"), bookingStatus));
		}
		if (paymentStatus != null) {
			predicates.add(cb.equal(paymentJoin.get("paymentStatus"), paymentStatus));
		}
		if (slotDate != null) {
			// This assumes only one slotDate per booking; you may need a subquery for
			// Multiple Slots
			Subquery<Long> subquery = cb.createQuery().subquery(Long.class);
			Root<BookingSlot> slotRoot = subquery.from(BookingSlot.class);
			subquery.select(slotRoot.get("booking").get("id")).where(cb
					.equal(cb.function("DATE", Date.class, slotRoot.get("slotDate")), java.sql.Date.valueOf(slotDate)));

			predicates.add(root.get("id").in(subquery));
		}
		if (fromBookingDate != null) {
			predicates.add(cb.greaterThanOrEqualTo(root.get("bookingDate"), fromBookingDate));
		}
		if (toBookingDate != null) {
			predicates.add(cb.lessThanOrEqualTo(root.get("bookingDate"), toBookingDate));
		}
		if (keyword != null && !keyword.trim().isEmpty()) {
			String like = "%" + keyword.toLowerCase() + "%";
			Predicate userNameMatch = cb.like(cb.lower(userJoin.get("name")), like);
			Predicate bookingIdMatch = cb.like(cb.toString(root.get("id")), like);
			predicates.add(cb.or(userNameMatch, bookingIdMatch));
		}
		return predicates;
	}
}

//	 @Override
//	public List<BookingDetail> filterBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
//	                                               PaymentStatus paymentStatus, LocalDate slotDate,
//	                                               Date fromBookingDate, Date toBookingDate, String keyword,
//	                                               Integer page, Integer size, String sortBy) {
//
//	        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
//	        CriteriaQuery<BookingDetail> cq = cb.createQuery(BookingDetail.class);
//	        Root<BookingDetail> bookingDetail = cq.from(BookingDetail.class);
//
//	        // Build a list of predicates (conditions)
//	        List<Predicate> predicates = buildPredicates(cb, bookingDetail, centerId, gameId, bookingStatus, paymentStatus,
//	                                                        slotDate, fromBookingDate, toBookingDate, keyword);
//
//	        // Combine all predicates with AND
//	        cq.where(predicates.toArray(new Predicate[0]));
//
//	        // Add sorting
//	        if (sortBy != null && !sortBy.isEmpty()) {
//	            cq.orderBy(cb.asc(bookingDetail.get(sortBy))); // You might want to handle asc/desc
//	        }
//
//	        // Create the query with pagination
//	        TypedQuery<BookingDetail> query = entityManager.createQuery(cq);
//	        query.setFirstResult(page * size);
//	        query.setMaxResults(size);
//
//	        return query.getResultList();
//	    }
//	 
//	 
//	 
//
//	    @Override
//	    public long countFilteredBookings(Integer centerId, Integer gameId, BookingStatus bookingStatus,
//	                                      PaymentStatus paymentStatus, LocalDate slotDate,
//	                                      Date fromBookingDate, Date toBookingDate, String keyword) {
//
//	        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
//	        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
//	        Root<BookingDetail> bookingDetail = cq.from(BookingDetail.class);
//
//	        // Count the results
//	        cq.select(cb.count(bookingDetail));
//
//	        // Build predicates for the WHERE clause
//	        List<Predicate> predicates = buildPredicates(cb, bookingDetail, centerId, gameId, bookingStatus, paymentStatus,
//	                                                        slotDate, fromBookingDate, toBookingDate, keyword);
//
//	        // Combine all predicates with AND
//	        cq.where(predicates.toArray(new Predicate[0]));
//
//	        TypedQuery<Long> query = entityManager.createQuery(cq);
//	        return query.getSingleResult();
//	    }
//
//	    /**
//	     * Helper method to build a list of JPA predicates (WHERE clauses).
//	     */
//	    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<BookingDetail> root,
//	                                            Integer centerId, Integer gameId, BookingStatus bookingStatus,
//	                                            PaymentStatus paymentStatus, LocalDate slotDate,
//	                                            Date fromBookingDate, Date toBookingDate, String keyword) {
//
//	        List<Predicate> predicates = new ArrayList<>();
//
//	        if (centerId != null) {
//	            predicates.add(cb.equal(root.get("centerId"), centerId));
//	        }
//	        if (gameId != null) {
//	            predicates.add(cb.equal(root.get("gameId"), gameId));
//	        }
//	        if (bookingStatus != null) {
//	            predicates.add(cb.equal(root.get("bookingStatus"), bookingStatus));
//	        }
//	        if (paymentStatus != null) {
//	            // Assuming the paymentStatus is part of a Payment object associated with BookingDetail
//	            // You may need to join the tables here, e.g., root.get("payment").get("paymentStatus")
//	            predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
//	        }
//	        if (slotDate != null) {
//	            predicates.add(cb.equal(root.get("slotDate"), slotDate));
//	        }
//	        if (fromBookingDate != null) {
//	            predicates.add(cb.greaterThanOrEqualTo(root.get("fromBookingDate"), fromBookingDate));
//	        }
//	        if (toBookingDate != null) {
//	            predicates.add(cb.lessThanOrEqualTo(root.get("toBookingDate"), toBookingDate));
//	        }
//	        if (keyword != null && !keyword.trim().isEmpty()) {
//	            // You can search across multiple fields for a keyword
//	            String likeKeyword = "%" + keyword.toLowerCase() + "%";
//	            Predicate keywordPredicate = cb.or(
//	                cb.like(cb.lower(root.get("userName")), likeKeyword),
//	                cb.like(cb.lower(root.get("bookingId")), likeKeyword) // Assuming 'bookingId' is a String field
//	            );
//	            predicates.add(keywordPredicate);
//	        }
//
//	        return predicates;
//	    }
//	}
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
//	    private String createBookingQuery(PaymentStatus paymentStatus, String sortBy, LocalDate slotDate) {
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
//        if (paymentStatus != null) {
//            query.append(isWhereAdded ? " AND " : " WHERE ");
//            isWhereAdded = true;
//           query.append(" b.paymentStatus = :paymentStatus ");
//       }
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