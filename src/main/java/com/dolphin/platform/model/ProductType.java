package com.dolphin.platform.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Document
public class ProductType {
	private String id;
	private String name;
}
