package com.orbita.satellite.core.base.dao;

        import com.orbita.satellite.core.base.entity.BaseMongoEntity;
        import org.springframework.data.mongodb.repository.MongoRepository;

public interface BaseMongoDao<T extends BaseMongoEntity> extends MongoRepository<T, String> {
}