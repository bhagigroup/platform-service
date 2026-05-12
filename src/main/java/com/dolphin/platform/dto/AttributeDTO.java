package com.dolphin.platform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AttributeDTO {
	private String id;
	private String attributeName;
	private String attributeValue;
	private String variantId;
}
