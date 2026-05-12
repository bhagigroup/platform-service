package com.dolphin.platform.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.DeliverySlot;

public interface DeliverySlotRepo extends MongoRepository<DeliverySlot, String> {

}
