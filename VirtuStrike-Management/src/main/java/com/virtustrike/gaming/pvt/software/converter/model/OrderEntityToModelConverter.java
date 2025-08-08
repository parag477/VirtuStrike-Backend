//package com.virtustrike.gaming.pvt.software.converter.model;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import org.springframework.data.domain.Page;
//import org.springframework.stereotype.Component;
//
//
//import com.unique.ltd.admin.entity.Order;
//import com.unique.ltd.admin.entity.User;
//import com.unique.ltd.admin.model.response.OrderResponseModel;
//
//@Component
//public class OrderEntityToModelConverter {
//
//	// FIND ORDER
//	public OrderResponseModel findOrder(Order order) {
//		if (order == null) {
//			return null;
//		}
//		OrderResponseModel orderResponse = new OrderResponseModel();
//		orderResponse.setOrderId(order.getId());
//		User user = order.getUser();
//
//		orderResponse.setUserId(user.getId());
//		orderResponse.setCustomerName(user.getFirstName() + " " + user.getLastName());
//		orderResponse.setEmailId(user.getEmail());
//		orderResponse.setPhoneNo(user.getPhoneNumber());
//		orderResponse.setAddress(user.getAddress());
//		orderResponse.setCreatedAt(user.getCreatedAt());
//
//		orderResponse.setOrderStatus(order.getOrderStatus());
//		orderResponse.setOrderDateTime(order.getOrderDate());
//		orderResponse.setProductName(order.getProduct().getName());
//		
//	
//		
//		orderResponse.setLastOrderDate(order.getCustomer().getLastOrderDate());
//		orderResponse.setTotalAmount(order.getTotalAmount());
//		return orderResponse;
//	}
//
//	// FIND ALL ORDER
//	public List<OrderResponseModel> findallOrder(List<Order> orderList) {
//		List<OrderResponseModel> newOrderResponseList = new ArrayList<>();
//		for (Order order : orderList) {
//			OrderResponseModel responseModel = new OrderResponseModel();
//			User user = order.getUser();
//
//			responseModel.setOrderId(order.getId());
//			responseModel.setUserId(order.getUser().getId());
//			responseModel.setCustomerName(order.getUser().getFirstName() + " " + order.getUser().getLastName());
//			responseModel.setEmailId(order.getUser().getEmail());
//			responseModel.setPhoneNo(order.getUser().getPhoneNumber());
//			responseModel.setAddress(order.getUser().getAddress());
//			responseModel.setOrderStatus(order.getOrderStatus());
//			responseModel.setTotalAmount(order.getTotalAmount());
//
//			responseModel.setProductName(order.getProduct().getName());
//			responseModel.setOrderDateTime(order.getOrderDate());
//		
//			responseModel.setLastOrderDate(order.getCustomer().getLastOrderDate());
//
//			newOrderResponseList.add(responseModel);
//		}
//		return newOrderResponseList;
//	}
//}