package com.dolphin.platform.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartRequest {
	private String productId;
	private String variantId;
	private Integer quantity;
	private String userId;
	private String cartId;
}
