package com.orbita.satellite.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.satellite.core.data.entity.Sensor;
import com.orbita.satellite.core.data.service.SensorService;
import com.orbita.satellite.data.dao.SensorDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Service
@Component
public class SensorServiceImpl
        extends BaseMongoServiceImpl<Sensor>
        implements SensorService {

    @Autowired
    private  SensorDao sensorDao;

    private SensorDao getDao() {
        return sensorDao;
    }

    @Override
    public List<Sensor> findEnabledBySatId(String satId) {
        return getDao().findEnabledBySatId(satId);
    }

}
