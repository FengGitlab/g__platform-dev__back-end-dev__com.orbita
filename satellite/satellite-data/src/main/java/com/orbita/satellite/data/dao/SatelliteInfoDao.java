package com.orbita.satellite.data.dao;


import com.orbita.satellite.core.base.dao.BaseMongoDao;
import com.orbita.satellite.core.data.entity.SatelliteInfo;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SatelliteInfoDao extends BaseMongoDao<SatelliteInfo> {

    @Query("{'satelliteID': {$eq: ?0}, 'disabled': false}")
    SatelliteInfo findEnalbedBySatelliteID(String satelliteID);

    @Query("{'satelliteID': {$in: ?0}, 'disabled': false}")
    List<SatelliteInfo> findEnalbedBySatelliteIDs(List<String> satelliteID);

    @Query("{'satelliteID':{$eq:?0}, 'disabled': false}")
    SatelliteInfo findBySatelliteID(String satelliteID);

}