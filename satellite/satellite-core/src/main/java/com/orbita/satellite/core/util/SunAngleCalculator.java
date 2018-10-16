package com.orbita.satellite.core.util;

import java.util.Calendar;
import java.util.Date;

public class SunAngleCalculator {
    private static final Double DEGREES_TO_RADIANS = 3.1416 / 180.0000;
    private static final Double RADIANS_TO_DEGREES = 180.0000 / 3.1416;
    private static final Double BEIJING_TIME_ZONE = 8.0;

    private SunAngleCalculator() {
    }

    public static Double calc(Double longitude, Double latitude, Date time)
            throws IllegalArgumentException {
        if (longitude == null
                || latitude == null
                || time == null
                || longitude > 180
                || latitude < -180
                || latitude > 90
                || latitude < -90) {
            throw new IllegalArgumentException("ILLEGAL_LONGITUDE_LATITUDE");
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(time);

        int timeHours = calendar.get(Calendar.HOUR_OF_DAY);
        int timeMinutes = calendar.get(Calendar.MINUTE);
        int date = calendar.get(Calendar.DATE);
        int month = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);

        if (month > 2) {
            month -= 3;
        } else {
            year -= 1;
            month += 9;
        }

        double hoursAfterMidnight = timeHours + timeMinutes / 60.0;

        double UT = hoursAfterMidnight - BEIJING_TIME_ZONE;

        double t = ((UT / 24.0) + date
                + Math.floor(30.6 * month + 0.5)
                + Math.floor(365.25 * (year - 1976))
                - 8707.5)
                / 36525.0;

        double obliquity = 23.4393 - 0.013 * t;

        double G = normalizeTo360(357.528 + 35999.05 * t);

        double C = (1.915 * Math.sin(G * DEGREES_TO_RADIANS))
                + (0.020 * Math.sin(2.0 * G * DEGREES_TO_RADIANS));

        double L = normalizeTo360(280.460 + (36000.770 * t) + C);

        double alpha = L - 2.466 * Math.sin(2.0 * L * DEGREES_TO_RADIANS)
                + 0.053 * Math.sin(4.0 * L * DEGREES_TO_RADIANS);

        double declination = Math.atan(Math.tan(obliquity * DEGREES_TO_RADIANS)
                * Math.sin(alpha * DEGREES_TO_RADIANS))
                * RADIANS_TO_DEGREES;

        double solarHourAngle = normalizeTo180(15 * (hoursAfterMidnight - 12));

        double altitudeAngle = RADIANS_TO_DEGREES * Math.asin(
                (Math.sin(latitude * DEGREES_TO_RADIANS) * Math.sin(declination * DEGREES_TO_RADIANS))
                        - (Math.cos(latitude * DEGREES_TO_RADIANS)
                        * Math.cos(declination * DEGREES_TO_RADIANS)
                        * Math.cos((solarHourAngle + 180)
                        * DEGREES_TO_RADIANS)));

        return ((int) (altitudeAngle * 10)) / 10.0;
    }

    private static Double normalizeTo360(Double theThing) {
        return (theThing - Math.floor(theThing / 360.0) * 360);
    }

    private static Double normalizeTo180(Double theThing) {
        theThing = normalizeTo360(theThing);
        if (theThing > 180) {
            theThing = theThing - 360;
        }
        return (theThing);
    }

}
