package com.orbita.satellite.core.data.service;

import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.data.entity.GroundStation;

import java.util.List;

public interface GroundStationService extends BaseMongoService<GroundStation> {

    List<GroundStation> findAllEnabled();
}
