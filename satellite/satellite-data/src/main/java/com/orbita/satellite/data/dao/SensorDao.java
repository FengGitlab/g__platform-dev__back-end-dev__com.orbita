package com.orbita.satellite.data.dao;

import com.orbita.satellite.core.base.dao.BaseMongoDao;
import com.orbita.satellite.core.data.entity.Sensor;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorDao extends BaseMongoDao<Sensor> {

    @Query("{'satelliteIds': {$eq: ?0}, 'disabled': false}")
    List<Sensor> findEnabledBySatId(String satId);

}