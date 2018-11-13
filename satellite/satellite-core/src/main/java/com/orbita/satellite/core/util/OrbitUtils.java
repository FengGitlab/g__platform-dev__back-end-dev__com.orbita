package com.orbita.satellite.core.util;

import uk.me.g4dpz.satellite.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class OrbitUtils {

    private OrbitUtils() {
    }

    public static void main(String[] args) {
        //2019-060A
        //1 44534U 19060A   19262.87727853 -.00000069  00000-0  00000+0 0  9998
        //2 44534  97.3999  13.4749 0012883 279.7958 239.0152 15.20711181    82
        //2019-060B
        //1 44535U 19060B   19262.71215345  .82443307  39044-5  51407-3 0  9991
        //2 44535  97.3604  13.3704 0154288 308.9010 149.3691 16.29129471    60
        //2019-060C
        //1 44536U 19060C   19262.73895042 -.00000069  00000-0  00000+0 0  9991
        //2 44536  97.3993  13.3462 0012457 283.7888 198.3691 15.20812808    75
        //2019-060D
        //1 44537U 19060D   19262.86600653 -.00000069  00000-0  00000+0 0  9998
        //2 44537  97.4010  13.4647 0012341 285.6489 172.1094 15.21012588    90
        //2019-060E
        //1 44538U 19060E   19262.87614667 -.00000070  00000-0  00000+0 0  9992
        //2 44538  97.4020  13.4812 0015024 287.4472 225.8925 15.21049899    93
        //2019-060F
        //1 44539U 19060F   19262.87707041 -.00000070  00000-0  00000+0 0  9992
        //2 44539  97.4003  13.4760 0014421 289.3137 229.7213 15.21354924    97

        String[] tle = new String[]{
                "2019-060B",
                "1 44535U 19060B   19262.71215345  .82443307  39044-5  51407-3 0  9991",
                "2 44535  97.3604  13.3704 0154288 308.9010 149.3691 16.29129471    60"
        };
        List<String> tleList = Arrays.asList(tle);

        SatPos satPos = getPosition(tleList, new Date());
        System.err.println(satPos);
    }

    public static SatPos getPosition(List<String> tleList, Date curr) {
        TLE tle = new TLE(tleList.toArray(new String[0]));
        Satellite satellite = SatelliteFactory.createSatellite(tle);
        GroundStationPosition groundStationPosition = new GroundStationPosition(0, 0, 0);
        return satellite.getPosition(groundStationPosition, curr);
    }

    public static List<SatPos> getPositions(List<String> tleList, Date start, Date stop, Long step) {
        List<SatPos> satPosList = new ArrayList<>();
        while (start.before(stop)) {
            SatPos satPos = getPosition(tleList, start);
            satPosList.add(satPos);
            start.setTime(start.getTime() + step);
        }
        return satPosList;
    }

}


