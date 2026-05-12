package com.dolphin.platform.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatusChangeRequest {
	private String orderId;
	private String statusId;
}
