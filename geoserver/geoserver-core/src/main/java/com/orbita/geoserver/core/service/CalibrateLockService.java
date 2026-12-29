package com.orbita.geoserver.core.service;

import com.orbita.geoserver.core.calibrate.CalibrateLock;
import org.springframework.data.mongodb.core.MongoTemplate;

public interface CalibrateLockService {
    MongoTemplate getTemplate();

    Class<CalibrateLock> getEntityClass();

    void save(CalibrateLock calibrateLock);

    CalibrateLock findLockedByGeoKey(String geoKey);
}
