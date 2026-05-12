package com.dolphin.platform.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dolphin.platform.dto.CartItem;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Document
public class Order {
	@Id
	private String id;
	private List<CartItem> orderItems;
	private Double total;
	private OrderStatus status;
	private String userId;
	private Address address;
	private String paymentMode;
	private DeliverySlot deliverySlot;
	private String paymentTransactionId;
	private String razorPayOrderId;
	private LocalDate deliveryDate;
	private LocalDateTime createAt;
	private Double tax;
	private Double deliveryCharges;
	private Double grandTotal;
	
}
