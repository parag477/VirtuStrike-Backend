//package com.virtustrike.gaming.pvt.software.converter.entity;
//
//import java.util.Optional;
//import java.util.Set;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.unique.ltd.admin.entity.Order;
//import com.unique.ltd.admin.model.request.OrderRequestModel;
//import com.unique.ltd.admin.repository.OrderRepo;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@Component
//public class OrderModelToEntityConverter {
//	@Autowired
//	private OrderRepo orderRepo;
//		
//	public Order updateOrder(OrderRequestModel updateOrderRequestModel,Order updateOrder) {
//		Optional<Order> optionalOrder = orderRepo.findById(updateOrderRequestModel.getOrderId());
//		if (optionalOrder.isEmpty()) {
//			throw new RuntimeException("Order not found for orderId: " + updateOrderRequestModel.getOrderId());
//		}	
//		Set<String> allowedStatuses = Set.of("Pending", "InProgress", "Delivered");
//		 String newStatus = updateOrderRequestModel.getOrderStatus();
//		    if (!allowedStatuses.contains(newStatus)) {
//		        throw new IllegalArgumentException("Invalid status: " + newStatus);
//		    }
//		    updateOrder.setOrderStatus(newStatus);
//		return updateOrder;
//	}			
//}