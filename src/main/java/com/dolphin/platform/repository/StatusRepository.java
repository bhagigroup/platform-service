package com.dolphin.platform.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.OrderStatus;
import java.util.Optional;


public interface StatusRepository extends MongoRepository<OrderStatus, String> {
	Optional<OrderStatus> findByName(String name);
}
