package com.orbita.satellite.core.data.service;

import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.data.entity.SensorMode;

import java.util.List;

public interface SensorModeService extends BaseMongoService<SensorMode> {

    List<SensorMode> findEnabledBySatId(String satId);

    SensorMode findByName(String name);

}
