package com.dolphin.platform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Document
public class Address {
	@Id
	private String id;
	private String name;
	private String address;
	private String landMark;
	private String city;
	private String state;
	private String country;
	private String pincode;
	private String mobile;
	private String email;
	private String userId;
	private String lattitude;
	private String longitude;
	private String addressType;
}
