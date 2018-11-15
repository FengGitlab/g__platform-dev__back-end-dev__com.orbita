package com.orbita.obdreq.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.obdreq.core.data.entity.CityGeopolygon;
import com.orbita.obdreq.core.data.service.CityGeopolygonService;
import com.orbita.obdreq.data.dao.CityGeopolygonDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Service
@Component
public class CityGeopolygonServiceImpl extends BaseMongoServiceImpl<CityGeopolygon> implements CityGeopolygonService {

    @Autowired
    private CityGeopolygonDao cityGeopolygonDao;

    @Override
    public CityGeopolygon findByAdmincode(String admincode) {
        return cityGeopolygonDao.findByAdmincode(admincode);
    }

    @Override
    public List<CityGeopolygon> findBylocation(double[] coordinates) {
        return cityGeopolygonDao.findBylocation(coordinates);
    }

    @Override
    public List<CityGeopolygon> findProvince(String code) {
        return cityGeopolygonDao.findProvince(code);
    }
}
