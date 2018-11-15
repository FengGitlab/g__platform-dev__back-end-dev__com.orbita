package com.orbita.obdreq.data.dao;

import com.orbita.obdreq.core.base.dao.BaseMongoDao;
import com.orbita.obdreq.core.data.entity.CityGeopolygon;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityGeopolygonDao extends BaseMongoDao<CityGeopolygon> {

    @Query("{'admincode':{'$eq':?0}}")
    CityGeopolygon findByAdmincode(String admincode);

    @Query("{'disabled':false},'polygon': {'$geoIntersects': {'$geometry':{ 'type' : 'Point', 'coordinates' :?0}}}}")
    List<CityGeopolygon> findBylocation(double[] coordinates);

    @Query("{'admincode':{'$regex':?0}}")
    List<CityGeopolygon> findProvince(String code);
}