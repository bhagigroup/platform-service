package com.dolphin.platform.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dolphin.platform.dto.AttributeDTO;

import lombok.Data;

@Data
@Document
public class Variant {
	@Id
    private String id;
	private String sku;
	private String name;
	private String description;
	private String specifications;
    private Double mrp;
    private Double discountedPrice;
    private Integer inventory;
    private List<Attachment> attachments;
    private List<AttributeDTO> attributes;
}
