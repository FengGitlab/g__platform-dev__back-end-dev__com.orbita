package com.orbita.obdreq.core.data.service;

import com.orbita.obdreq.core.base.service.BaseMongoService;
import com.orbita.obdreq.core.data.entity.CityGeopolygon;

import java.util.List;

public interface CityGeopolygonService extends BaseMongoService<CityGeopolygon> {

    CityGeopolygon findByAdmincode(String admincode);

    List<CityGeopolygon> findBylocation(double[] coordinates);

    List<CityGeopolygon> findProvince(String code);

}
