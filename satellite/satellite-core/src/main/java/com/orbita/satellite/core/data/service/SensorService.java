package com.orbita.satellite.core.data.service;

import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.data.entity.Sensor;

import java.util.List;

public interface SensorService extends BaseMongoService<Sensor> {

    List<Sensor> findEnabledBySatId(String satId);

}
