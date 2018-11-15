package com.orbita.obdreq.core.base.dao;

import com.orbita.obdreq.core.base.entity.BaseMongoEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BaseMongoDao<T extends BaseMongoEntity> extends MongoRepository<T, String> {
}