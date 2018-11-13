package com.orbita.satellite.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.satellite.core.data.entity.SatelliteInfo;
import com.orbita.satellite.core.data.entity.SatellitePosition;
import com.orbita.satellite.core.data.service.SatellitePositionService;
import com.orbita.satellite.core.util.EmptyUtils;
import com.orbita.satellite.core.util.OrbitUtils;
import com.orbita.satellite.core.util.SunAngleCalculator;
import com.orbita.satellite.data.dao.SatellitePositionDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import uk.me.g4dpz.satellite.SatPos;

import java.util.*;

@Service
@Component
public class SatellitePositionServiceImpl
        extends BaseMongoServiceImpl<SatellitePosition>
        implements SatellitePositionService {

    @Autowired
    private SatelliteInfoServiceImpl satelliteInfoService;

    @Autowired
    private SatellitePositionDao satellitePositionDao;

    private SatellitePositionDao getDao() {
        return satellitePositionDao;
    }

    @Override
    public void calcAll(Date start, Date stop, Long step) {
        List<SatelliteInfo> satelliteInfos = satelliteInfoService.findEnabledAll();
        if (EmptyUtils.isNotEmpty(satelliteInfos)) {
            satelliteInfos.forEach(satInfo -> {
                if (EmptyUtils.isNotEmpty(satInfo.getCode())) {
                    calcByCode(satInfo.getCode(), start, stop, step);
                }
            });
        }
    }

    private void calcByCode(String code, Date start, Date stop, Long step) {
        SatelliteInfo satelliteInfo = satelliteInfoService.findEnabledByCode(code);
        if (satelliteInfo != null) {
            new Thread(() -> {
                List<SatPos> satPosList = OrbitUtils.getPositions(satelliteInfo.getTle(), start, stop, step);
                if (EmptyUtils.isEmpty(satPosList)) {
                    return;
                }
                Query query = new Query();
                query.addCriteria(Criteria.where("code").is(code));
                getTemplate().remove(query, SatellitePosition.class);
                satPosList.parallelStream().forEach(satPos -> {
                    double longitude = satPos.getLongitude() * 180.0 / Math.PI;
                    double latitude = satPos.getLatitude() * 180.0 / Math.PI;
                    if (longitude > 180) {
                        longitude -= 360;
                    }
                    double sunAngle = SunAngleCalculator.calc(longitude, latitude, satPos.getTime());
                    SatellitePosition position = new SatellitePosition();
                    position.setCode(code);
                    position.setLocation(new Point(longitude, latitude));
                    position.setAltitude(satPos.getAltitude());
                    position.setPassTime(satPos.getTime());
                    position.setSunAngle(sunAngle);
                    getTemplate().save(position);
                });
            }).start();
        }
    }

    private SatellitePosition findCurr(String code, List<String> tle, Date curr) {
        SatPos satPos = OrbitUtils.getPosition(tle, curr);
        double longitude = satPos.getLongitude() * 180.0 / Math.PI;
        double latitude = satPos.getLatitude() * 180.0 / Math.PI;
        if (longitude > 180) {
            longitude -= 360;
        }
        double sunAngle = SunAngleCalculator.calc(longitude, latitude, satPos.getTime());
        SatellitePosition position = new SatellitePosition();
        position.setCode(code);
        position.setLocation(new Point(longitude, latitude));
        position.setAltitude(satPos.getAltitude());
        position.setPassTime(satPos.getTime());
        position.setSunAngle(sunAngle);
        return position;
    }

    @Override
    public List<Date[]> findPass(Double longitude, Double latitude, String code) {
        SatelliteInfo satelliteInfo = satelliteInfoService.findEnabledByCode(code);
        List<SatellitePosition> positions = getDao().findNear(
                code,
                new Double[]{longitude, latitude},
                satelliteInfo.getWidth(),
                Sort.by(Sort.Direction.ASC, "passTime"));

        List<Integer> startIndexes = new ArrayList<>();
        long step = getStep(code);
        if (step < 0) {
            return null;
        }
        for (int i = 0; i < positions.size(); i++) {
            if (i == 0 || positions.get(i).getPassTime().getTime() - positions.get(i - 1).getPassTime().getTime() > step) {
                startIndexes.add(i);
            }
        }

        List<Date[]> timeSlots = new ArrayList<>();
        for (int i = 0; i < startIndexes.size(); i++) {
            Date start = positions.get(startIndexes.get(i)).getPassTime();
            Date stop;
            if (i == startIndexes.size() - 1) {
                stop = positions.get(positions.size() - 1).getPassTime();
            } else {
                stop = positions.get(startIndexes.get(i + 1) - 1).getPassTime();
            }
            timeSlots.add(new Date[]{start, stop});
        }

        return timeSlots;
    }

    private Long getStep(String code) {
        Query query = new Query();
        query.addCriteria(Criteria.where("code").is(code));
        query.with(Sort.by(Sort.Direction.ASC, "passTime"));
        query.limit(2);
        List<SatellitePosition> positions = getTemplate().find(query, SatellitePosition.class);
        if (EmptyUtils.isNotEmpty(positions) && positions.size() == 2) {
            return positions.get(1).getPassTime().getTime() - positions.get(0).getPassTime().getTime();
        } else {
            return -1L;
        }
    }

    @Override
    public Map<String, Object> findCycle(String code, Date curr, Long step) {
        SatelliteInfo satelliteInfo = satelliteInfoService.findEnabledByCode(code);
        if (satelliteInfo == null || EmptyUtils.isEmpty(satelliteInfo.getTle()) || satelliteInfo.getTle().size() != 3) {
            return null;
        }

        List<double[]> cycle = new ArrayList<>();
        int currIndex;

        Date prevTime = new Date(curr.getTime() - step);
        SatellitePosition currPosition = findCurr(code, satelliteInfo.getTle(), curr);
        while (true) {
            cycle.add(0, new double[]{currPosition.getLocation().getX(), currPosition.getLocation().getY()});
            SatellitePosition prevPosition = findCurr(code, satelliteInfo.getTle(), prevTime);
            if (currPosition.getLocation().getX() * prevPosition.getLocation().getX() < -(90 * 90)) {
                break;
            }
            currPosition = prevPosition;
            prevTime.setTime(prevTime.getTime() - step);
        }

        currIndex = cycle.size() - 1;

        Date nextTime = new Date(curr.getTime() + step);
        currPosition = findCurr(code, satelliteInfo.getTle(), new Date(curr.getTime()));
        while (true) {
            if (!currPosition.getPassTime().equals(curr)) {
                cycle.add(new double[]{currPosition.getLocation().getX(), currPosition.getLocation().getY()});
            }
            SatellitePosition nextPosition = findCurr(code, satelliteInfo.getTle(), nextTime);
            if (currPosition.getLocation().getX() * nextPosition.getLocation().getX() < -(90 * 90)) {
                break;
            }
            currPosition = nextPosition;
            nextTime.setTime(nextTime.getTime() + step);
        }

        Map<String, Object> resultMap = new LinkedHashMap<>();
        resultMap.put("cycle", cycle);
        resultMap.put("currIndex", currIndex);
        resultMap.put("currTime", curr.getTime());
        resultMap.put("step", step);

        return resultMap;
    }

}
