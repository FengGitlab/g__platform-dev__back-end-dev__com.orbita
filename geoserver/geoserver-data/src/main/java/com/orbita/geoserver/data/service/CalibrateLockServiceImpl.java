package com.orbita.geoserver.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.geoserver.core.calibrate.CalibrateLock;
import com.orbita.geoserver.core.service.CalibrateLockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

@Service
@Component
public class CalibrateLockServiceImpl implements CalibrateLockService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public MongoTemplate getTemplate() {
        return mongoTemplate;
    }

    @Override
    public Class<CalibrateLock> getEntityClass() {
        return CalibrateLock.class;
    }

    @Override
    public void save(CalibrateLock calibrateLock) {
        getTemplate().save(calibrateLock);
    }

    @Override
    public CalibrateLock findLockedByGeoKey(String geoKey) {
        Query query = new Query();
        query.addCriteria(Criteria.where("geoKey").is(geoKey));
        query.addCriteria(Criteria.where("lockState").is(CalibrateLock.LockStateEnum.LOCK));
        query.with(Sort.by(Sort.Direction.DESC, "time"));
        return getTemplate().findOne(query, getEntityClass());
    }

}
