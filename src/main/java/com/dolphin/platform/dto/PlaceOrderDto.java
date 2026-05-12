package com.dolphin.platform.dto;

import java.time.LocalDate;

import com.dolphin.platform.model.Address;
import com.dolphin.platform.model.DeliverySlot;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlaceOrderDto {
	private String cartId;
	private String userId;
	private Address address;
	private String paymentMode;
	private DeliverySlot deliverySlot;
	private LocalDate deliveryDate;
	private String paymentTransactionId;
	private String razorPayOrderId;
	private Boolean isNewAddress;
}
