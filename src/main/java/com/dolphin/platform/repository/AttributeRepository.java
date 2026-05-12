package com.dolphin.platform.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.VariantAttributes;

public interface AttributeRepository extends MongoRepository<VariantAttributes, String> {

}
