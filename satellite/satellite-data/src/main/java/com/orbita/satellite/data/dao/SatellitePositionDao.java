package com.orbita.satellite.data.dao;

import com.orbita.satellite.core.base.dao.BaseMongoDao;
import com.orbita.satellite.core.data.entity.SatellitePosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface SatellitePositionDao extends BaseMongoDao<SatellitePosition> {

    @Query("{'code': {'$eq':?0}," +
            "'location':{'$near': {'$geometry': {'type': 'Point','coordinates': ?1}, $maxDistance:?2}}}")
    List<SatellitePosition> findNear(
            String code,
            Double[] coordinates,
            Double maxDistance,
            Sort sort);

}
