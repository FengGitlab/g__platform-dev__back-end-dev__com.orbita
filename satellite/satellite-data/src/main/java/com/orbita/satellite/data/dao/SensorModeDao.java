package com.orbita.satellite.data.dao;

import com.orbita.satellite.core.base.dao.BaseMongoDao;
import com.orbita.satellite.core.data.entity.SensorMode;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorModeDao extends BaseMongoDao<SensorMode> {

    @Query("{'satelliteIds': {$eq: ?0}, 'disabled': false}")
    List<SensorMode> findEnabledBySatId(String satId);

    @Query("{'name': {$eq: ?0}, 'disabled': false}")
    SensorMode findByName(String name);

}