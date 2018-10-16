package com.orbita.geoserver.core.util;

import java.util.Random;

public class RandomUtils {

    private RandomUtils() {
    }

    public static Long nextLong(Long min, Long max) {
        return min + (((long) (new Random().nextDouble() * (max - min))));
    }

}
