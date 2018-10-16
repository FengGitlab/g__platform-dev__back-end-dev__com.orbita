package com.orbita.satellite.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.satellite.core.data.entity.SensorMode;
import com.orbita.satellite.core.data.service.SensorModeService;
import com.orbita.satellite.data.dao.SensorModeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Service
@Component
public class SensorModeServiceImpl
        extends BaseMongoServiceImpl<SensorMode>
        implements SensorModeService {

    @Autowired
    private  SensorModeDao sensorModeDao;

    private SensorModeDao getDao() {
        return sensorModeDao;
    }

    @Override
    public List<SensorMode> findEnabledBySatId(String satId) {
        return getDao().findEnabledBySatId(satId);
    }

    @Override
    public SensorMode findByName(String name) {
        return getDao().findByName(name);
    }

}
