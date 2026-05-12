package com.dolphin.platform.response;

import java.time.LocalDate;
import java.util.List;

import com.dolphin.platform.model.DeliverySlot;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeliverySlotsResponse {
	private LocalDate date;
	private List<DeliverySlot> deliverySlots;
}
