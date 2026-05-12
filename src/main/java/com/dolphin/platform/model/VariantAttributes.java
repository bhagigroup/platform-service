package com.dolphin.platform.model;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document
public class VariantAttributes {
	private String id;
	private String attributeName;
	private String attributeValue;
	private String variantId;
}
