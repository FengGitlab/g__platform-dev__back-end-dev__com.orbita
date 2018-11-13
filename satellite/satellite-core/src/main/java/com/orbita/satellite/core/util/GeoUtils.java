package com.orbita.satellite.core.util;

import com.google.common.collect.Lists;

import java.util.List;

public class GeoUtils {

    private static final double EARTH_RADIUS = 6378.137;

    /**
     * 纬度1度对应的公里数，取平均值111km
     */
    private static final Double LAT_DISTANCE = 111.0;

    private GeoUtils() {
    }

    private static Double rad(Double d) {
        return d * Math.PI / 180.0;
    }

    public static List<Double[]> circle(Double lng, Double lat, Double radius) {
        List<Double[]> coordinatesList = Lists.newArrayList();

        for (double degree = -90; degree <= 90; degree += 0.01) {
            double a = rad(lat) - rad(degree);
            double k = Math.pow(Math.sin(a / 2), 2);
            double l = Math.cos(rad(lat)) * Math.cos(rad(degree));
            double r = Math.asin(Math.sqrt((Math.pow(Math.sin(radius / EARTH_RADIUS / 2), 2) - k) / l)) * 2;

            double radLeft = rad(lng) - r;
            double radRight = rad(lng) + r;

            if (!Double.isNaN(radLeft) && !Double.isNaN(radRight)) {
                coordinatesList.add(new Double[]{radLeft * 180.0 / Math.PI, degree});
                coordinatesList.add(0, new Double[]{radRight * 180.0 / Math.PI, degree});
            }
        }

        return coordinatesList;
    }

    public static Double calcArea(List<Double[]> points) {
        points.add(points.get(0));
        double area = 0;
        if (points.size() > 2) {
            for (int i = 0; i < points.size() - 1; i++) {
                Double[] p1 = points.get(i);
                Double[] p2 = points.get(i + 1);
                area += rad(p2[0] - p1[0]) * (2 + Math.sin(rad(p1[1])) + Math.sin(rad(p2[1])));
            }
            area = area * 6378137.0 * 6378137.0 / (2.0 * 1000000);
        }
        return Math.abs(area);
    }

}
