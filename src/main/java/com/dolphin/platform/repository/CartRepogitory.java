package com.dolphin.platform.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.Cart;

public interface CartRepogitory extends MongoRepository<Cart, String> {
	Optional<Cart> findByUserId(String userId);
	void deleteById(String id);
}
