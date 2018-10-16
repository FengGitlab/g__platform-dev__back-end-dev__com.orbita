package com.orbita.satellite.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.satellite.core.data.entity.GroundStation;
import com.orbita.satellite.core.data.service.GroundStationService;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

@Service
@Component
public class GroundStationServiceImpl
        extends BaseMongoServiceImpl<GroundStation>
        implements GroundStationService {

    @Override
    public List<GroundStation> findAllEnabled() {
        return getTemplate().find(new Query(Criteria.where("disabled").is(Boolean.FALSE)), getEntityClass());
    }

}
