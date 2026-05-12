package com.dolphin.platform.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
@Document(collection = "f_products")
public class Product {
	@Id
    private String id;
	@JsonProperty("Name")
    private String name;
	@JsonProperty("Description")
    private String description;
	private String categoryId;
	private String subCategoryId;
	private String price;
	private String mrp;
	private List<Attachment> attachments;
	private List<Variant> variants;
	private String orgId;
	private Boolean isPopular;
	private Boolean isBestSeller;
	private String deliveryTime;
}
