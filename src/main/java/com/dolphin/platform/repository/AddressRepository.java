package com.dolphin.platform.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.Address;

public interface AddressRepository extends MongoRepository<Address, String> {
	List<Address> findByUserId(String userId);
}
