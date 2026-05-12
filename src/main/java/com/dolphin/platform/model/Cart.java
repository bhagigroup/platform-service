package com.dolphin.platform.model;

import java.util.LinkedList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dolphin.platform.dto.CartItem;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Document
public class Cart {
	@Id
	private String id;
	private String userId;
	private LinkedList<CartItem> itemList;
	private Double total;
	private Double grandTotal;
	private Double deliveryCharges;
}
