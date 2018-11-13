package com.orbita.satellite.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.satellite.core.data.entity.SatelliteInfo;
import com.orbita.satellite.core.data.service.SatelliteInfoService;
import com.orbita.satellite.core.util.EmptyUtils;
import com.orbita.satellite.core.util.TleUtils;
import com.orbita.satellite.data.dao.SatelliteInfoDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.ConnectException;
import java.util.Date;
import java.util.List;

@Service
@Component
public class SatelliteInfoServiceImpl
        extends BaseMongoServiceImpl<SatelliteInfo>
        implements SatelliteInfoService {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private SatelliteInfoDao satelliteInfoDao;

    private SatelliteInfoDao getDao() {
        return satelliteInfoDao;
    }

    @Override
    @Scheduled(cron = "${tle.update.cron}")
    public void updateEnabledSatelliteTle() {
        logger.info("Start to update tle.");
        new Thread(() -> {
            Query query = new Query();
            query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
            List<SatelliteInfo> satellites = getTemplate().find(query, SatelliteInfo.class);
            satellites.forEach(sat -> {
                String code = sat.getCode();

                if (EmptyUtils.isNotEmpty(code)) {
                    try {
                        List<String> tle = TleUtils.getTleByCodeFromInternet(code);
                        if (EmptyUtils.isNotEmpty(tle)) {
                            sat.setTle(tle);
                            save(sat);
                            logger.info("Success updating tle of " + code + ".");
                        }
                    } catch (ConnectException e) {
                        e.printStackTrace();
                    }
                }
            });
        }).start();
    }

    @Override
    public void save(SatelliteInfo satellite) {
        satellite.setUpdateTime(new Date());
        getTemplate().save(satellite);
    }

    @Override
    public SatelliteInfo findEnalbedBySatelliteID(String satelliteID) {
        return getDao().findEnalbedBySatelliteID(satelliteID);
    }

    @Override
    public List<SatelliteInfo> findEnalbedBySatelliteIDs(List<String> satelliteIDs) {
        return getDao().findEnalbedBySatelliteIDs(satelliteIDs);
    }

    @Override
    public SatelliteInfo findEnabledByCode(String code) {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        query.addCriteria(Criteria.where("code").is(code));
        return getTemplate().findOne(query, getEntityClass());
    }

    @Override
    public List<SatelliteInfo> findEnabledAll() {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        return getTemplate().find(query, getEntityClass());
    }

    @Override
    public List<SatelliteInfo> findEnabledByResolution(List<Double> resolutions) {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        query.addCriteria(Criteria.where("resolution").in(resolutions));
        return getTemplate().find(query, getEntityClass());
    }

}
