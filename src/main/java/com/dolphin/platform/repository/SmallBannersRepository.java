package com.dolphin.platform.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dolphin.platform.model.SmallBanners;


public interface SmallBannersRepository extends MongoRepository<SmallBanners, String> {

}
