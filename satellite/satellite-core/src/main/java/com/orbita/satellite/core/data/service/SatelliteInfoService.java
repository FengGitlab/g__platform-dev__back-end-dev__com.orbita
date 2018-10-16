package com.orbita.satellite.core.data.service;

import com.orbita.satellite.core.base.service.BaseMongoService;
import com.orbita.satellite.core.data.entity.SatelliteInfo;

import java.util.List;

public interface SatelliteInfoService extends BaseMongoService<SatelliteInfo> {

    void updateEnabledSatelliteTle();

    SatelliteInfo findEnalbedBySatelliteID(String satelliteID);

    List<SatelliteInfo> findEnalbedBySatelliteIDs(List<String> satelliteIDs);

    SatelliteInfo findEnabledByCode(String code);

    List<SatelliteInfo> findEnabledAll();

    List<SatelliteInfo> findEnabledByResolution(List<Double> resolutions);
}
